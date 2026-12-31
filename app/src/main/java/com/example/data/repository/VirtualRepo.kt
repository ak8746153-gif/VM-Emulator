package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.db.IsoDroidDao
import com.example.data.engine.ApkInspector
import com.example.data.engine.IsoShellEngine
import com.example.data.engine.ShellResult
import com.example.data.engine.VirtualFsManager
import com.example.data.model.AppCatalog
import com.example.data.model.CatalogApp
import com.example.data.model.FsEntry
import com.example.data.model.InspectedApk
import com.example.data.model.InstalledApp
import com.example.data.model.LogEntry
import com.example.data.model.PendingPackageInstall
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.VirtualBookmark
import com.example.data.model.VirtualHabit
import com.example.data.model.VirtualInstance
import com.example.data.model.VirtualNote
import com.example.data.model.VirtualNotification
import com.example.data.model.VirtualTask
import com.example.data.model.VmSnapshot
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class VirtualRepo(
    private val context: Context,
    private val dao: IsoDroidDao,
    val fsManager: VirtualFsManager
) {
    val shellEngine = IsoShellEngine(fsManager)
    val downloadManager = com.example.data.engine.BrowserDownloadManager(fsManager)

    fun observeInstances(): Flow<List<VirtualInstance>> = dao.observeInstances()
    fun observeApps(instanceId: String): Flow<List<InstalledApp>> = dao.observeApps(instanceId)
    fun observeInspectedApks(instanceId: String): Flow<List<InspectedApk>> = dao.observeInspectedApks(instanceId)
    fun observeAllInspectedApks(): Flow<List<InspectedApk>> = dao.observeAllInspectedApks()
    fun observeNotifications(instanceId: String): Flow<List<VirtualNotification>> = dao.observeNotifications(instanceId)
    fun observeNotes(instanceId: String): Flow<List<VirtualNote>> = dao.observeNotes(instanceId)
    fun observeBookmarks(instanceId: String): Flow<List<VirtualBookmark>> = dao.observeBookmarks(instanceId)
    fun observeTasks(instanceId: String): Flow<List<VirtualTask>> = dao.observeTasks(instanceId)
    fun observeHabits(instanceId: String): Flow<List<VirtualHabit>> = dao.observeHabits(instanceId)
    fun observeSnapshots(instanceId: String): Flow<List<VmSnapshot>> = dao.observeSnapshots(instanceId)
    fun observeLogs(instanceId: String): Flow<List<LogEntry>> = dao.observeLogs(instanceId)

    suspend fun getInspectedApkById(id: String): InspectedApk? = dao.getInspectedApkById(id)

    suspend fun ensureSeeded(): VirtualInstance? {
        if (dao.countInstances() == 0) {
            val primary = createInstance(
                name = "Core Sandbox",
                androidVersion = "Android 15",
                apiLevel = 35,
                buildFingerprint = AppCatalog.androidProfiles[1].third,
                deviceProfile = "IsoPhone 15 Pro",
                ramLimitMb = 4096,
                cpuCores = 4,
                screenDpi = 420,
                wallpaperKey = "emerald",
                displayPreset = "PHONE",
                starterStorePkgs = listOf("io.sandbox.tasks", "io.sandbox.timer", "io.sandbox.snake")
            )
            createInstance(
                name = "Tablet Studio",
                androidVersion = "Android 16",
                apiLevel = 36,
                buildFingerprint = AppCatalog.androidProfiles[0].third,
                deviceProfile = "IsoPad 16 Ultra",
                ramLimitMb = 6144,
                cpuCores = 6,
                screenDpi = 320,
                wallpaperKey = "cobalt",
                displayPreset = "TABLET",
                starterStorePkgs = listOf("io.sandbox.converter", "io.sandbox.canvas", "io.sandbox.webcalc")
            )
            return primary
        }
        return null
    }

    suspend fun createInstance(
        name: String,
        androidVersion: String,
        apiLevel: Int,
        buildFingerprint: String,
        deviceProfile: String,
        ramLimitMb: Int,
        cpuCores: Int,
        screenDpi: Int,
        wallpaperKey: String,
        displayPreset: String = "PHONE",
        starterStorePkgs: List<String> = emptyList()
    ): VirtualInstance {
        val instance = VirtualInstance(
            id = "vm_${UUID.randomUUID().toString().take(8)}",
            name = name.trim().ifEmpty { "Sandbox VM" },
            androidVersion = androidVersion,
            apiLevel = apiLevel,
            buildFingerprint = buildFingerprint,
            deviceProfile = deviceProfile.trim().ifEmpty { "IsoPhone" },
            ramLimitMb = ramLimitMb,
            cpuCores = cpuCores,
            screenDpi = screenDpi,
            wallpaperKey = wallpaperKey,
            displayPreset = displayPreset
        )
        dao.upsertInstance(instance)
        fsManager.provisionInstanceFs(instance)

        val systemEntities = AppCatalog.systemApps.map { it.toEntity(instance.id, isSystem = true) }
        val extraEntities = AppCatalog.storeApps
            .filter { it.packageName in starterStorePkgs }
            .map { it.toEntity(instance.id, isSystem = false) }
        dao.insertApps(systemEntities + extraEntities)

        dao.upsertNote(
            VirtualNote(
                instanceId = instance.id,
                title = "Welcome to ${instance.name}",
                body = "Everything inside ${instance.name}—apps, notes, media vault images, notifications, and shell files—is isolated from the host Android system and other containers."
            )
        )
        dao.insertBookmark(
            VirtualBookmark(instanceId = instance.id, title = "MDN Web Docs", url = "https://developer.mozilla.org")
        )
        dao.insertBookmark(
            VirtualBookmark(instanceId = instance.id, title = "Android Developers", url = "https://developer.android.com")
        )
        dao.upsertTask(
            VirtualTask(instanceId = instance.id, title = "Try installing an APK or HTML5 app")
        )
        dao.upsertHabit(
            VirtualHabit(instanceId = instance.id, name = "Sandbox Check", count = 1, target = 5)
        )
        postNotification(
            instance.id,
            title = "Container Provisioned",
            body = "${instance.androidVersion} (${instance.deviceProfile}) is isolated and ready to boot.",
            sourceApp = "System"
        )
        log(instance.id, "I", "ContainerInit", "Provisioned isolated container ${instance.id} ($androidVersion)")
        return instance
    }

    suspend fun cloneInstance(source: VirtualInstance): VirtualInstance {
        val cloned = source.copy(
            id = "vm_${UUID.randomUUID().toString().take(8)}",
            name = "${source.name} Clone",
            isRunning = false,
            createdAt = System.currentTimeMillis(),
            lastBootedAt = 0L
        )
        dao.upsertInstance(cloned)
        fsManager.cloneInstanceFs(source.id, cloned.id)
        val apps = dao.getAppsSync(source.id).map { it.copy(id = 0, instanceId = cloned.id) }
        dao.insertApps(apps)
        val notes = dao.getNotesSync(source.id).map { it.copy(id = 0, instanceId = cloned.id) }
        notes.forEach { dao.upsertNote(it) }
        postNotification(cloned.id, "Container Cloned", "Cloned state from ${source.name}.", "System", "#38BDF8")
        log(cloned.id, "I", "ContainerClone", "Cloned state and filesystem from ${source.name}")
        return cloned
    }

    suspend fun updateInstance(instance: VirtualInstance) = dao.updateInstance(instance)

    suspend fun markBooted(instance: VirtualInstance) {
        val updated = instance.copy(isRunning = true, lastBootedAt = System.currentTimeMillis())
        dao.updateInstance(updated)
        postNotification(instance.id, "Sandbox Active", "Jailed filesystem mounted (${instance.androidVersion}).", "BootManager", "#3DDC84")
        log(instance.id, "S", "BootManager", "Virtual OS booted (${instance.androidVersion}, ${instance.ramLimitMb} MB cap, jail=enforcing)")
    }

    suspend fun markStopped(instance: VirtualInstance) {
        dao.updateInstance(instance.copy(isRunning = false))
        log(instance.id, "I", "BootManager", "Container ${instance.id} suspended cleanly")
    }

    suspend fun deleteInstance(instanceId: String) {
        dao.deleteAllAppsForInstance(instanceId)
        dao.deleteAllApksForInstance(instanceId)
        dao.clearNotifications(instanceId)
        dao.deleteAllNotesForInstance(instanceId)
        dao.deleteAllBookmarksForInstance(instanceId)
        dao.deleteAllTasksForInstance(instanceId)
        dao.deleteAllHabitsForInstance(instanceId)
        dao.deleteAllSnapshotsForInstance(instanceId)
        dao.clearLogs(instanceId)
        dao.deleteInstance(instanceId)
        fsManager.deleteInstanceFs(instanceId)
    }

    suspend fun wipeInstanceData(instance: VirtualInstance) {
        dao.deleteAllNotesForInstance(instance.id)
        dao.deleteAllTasksForInstance(instance.id)
        dao.deleteAllHabitsForInstance(instance.id)
        dao.deleteAllApksForInstance(instance.id)
        dao.deleteAllAppsForInstance(instance.id)
        dao.clearNotifications(instance.id)
        fsManager.wipeInstanceFs(instance)
        dao.insertApps(AppCatalog.systemApps.map { it.toEntity(instance.id, isSystem = true) })
        postNotification(instance.id, "Factory Reset", "Container restored to clean system apps.", "System", "#FBBF24")
        log(instance.id, "W", "FactoryReset", "Wiped container data and restored clean system apps")
    }

    suspend fun installCatalogApp(instanceId: String, app: CatalogApp) {
        dao.insertApp(app.toEntity(instanceId, isSystem = false))
        fsManager.createDirectory(instanceId, "/data/app/${app.packageName}")
        fsManager.createDirectory(instanceId, "/data/user/0/${app.packageName}")
        postNotification(instanceId, "App Installed", "${app.appName} is ready on your home screen.", "PackageMgr", app.accentHex)
        log(instanceId, "I", "PackageManager", "Installed ${app.appName} (${app.packageName}) locally in container")
    }

    suspend fun installCustomHtmlApp(
        instanceId: String,
        name: String,
        packageName: String,
        htmlSource: String,
        accentHex: String
    ) {
        val cleanPkg = packageName.trim().lowercase().replace(Regex("[^a-z0-9._]"), "")
            .ifEmpty { "io.webapp.${System.currentTimeMillis() % 10000}" }
        val app = InstalledApp(
            instanceId = instanceId,
            packageName = cleanPkg,
            appName = name.trim().ifEmpty { "WebApp" },
            versionName = "1.0.0",
            category = "HTML5",
            runtimeType = "HTML5_SANDBOX",
            iconKey = "html5",
            accentHex = accentHex,
            isSystemApp = false,
            sizeKb = ((htmlSource.length / 1024) + 12).toLong(),
            htmlSource = htmlSource
        )
        dao.insertApp(app)
        fsManager.writeTextFile(instanceId, "/data/app/$cleanPkg/index.html", htmlSource)
        postNotification(instanceId, "WebApp Installed", "${app.appName} sandboxed inside WebBox runtime.", "WebBox", accentHex)
        log(instanceId, "I", "WebBoxRuntime", "Installed sandboxed HTML5 app ${app.appName} ($cleanPkg)")
    }

    suspend fun parseDocumentForInstaller(uri: Uri, instanceId: String): Result<PendingPackageInstall> {
        return ApkInspector.parseDocumentUri(context, uri, instanceId)
    }

    suspend fun parseLocalPackageFile(file: java.io.File, instanceId: String): Result<PendingPackageInstall> {
        return ApkInspector.parseLocalFile(file, instanceId)
    }

    suspend fun commitQuarantinedApkInstall(apk: InspectedApk) {
        val storedApk = apk.copy(isInstalledOnLauncher = true)
        dao.insertInspectedApk(storedApk)
        val displayTitle = apk.fileName.substringBeforeLast(".")
            .replace('_', ' ')
            .replace('-', ' ')
            .take(18)
            .ifBlank { "APK Package" }
        val appEntity = InstalledApp(
            instanceId = apk.instanceId,
            packageName = apk.packageHint,
            appName = displayTitle,
            versionName = "static",
            category = "APK",
            runtimeType = "APK_QUARANTINE",
            iconKey = "apk",
            accentHex = "#FBBF24",
            isSystemApp = false,
            sizeKb = (apk.fileSizeBytes / 1024L).coerceAtLeast(1L),
            quarantinedApkId = apk.id
        )
        dao.insertApp(appEntity)
        fsManager.writeTextFile(
            apk.instanceId,
            "/data/app/${apk.packageHint}/inspect.txt",
            buildString {
                appendLine("File: ${apk.fileName}")
                appendLine("Package Hint: ${apk.packageHint}")
                appendLine("Size: ${apk.fileSizeBytes} bytes")
                appendLine("SHA-256: ${apk.sha256}")
                appendLine("DEX Count: ${apk.dexCount}")
                appendLine("Native ABIs: ${apk.nativeAbis}")
                appendLine("Manifest Present: ${apk.hasManifest} (${apk.manifestBytes} B)")
                appendLine("Signature Present: ${apk.hasSignature}")
                appendLine("Status: ${apk.quarantineStatus} (no dynamic code execution)")
            }
        )
        postNotification(
            apk.instanceId,
            title = "APK Quarantined",
            body = "$displayTitle added to launcher for safe static inspection.",
            sourceApp = "Installer",
            accentHex = "#FBBF24"
        )
        log(apk.instanceId, "W", "ApkQuarantine", "Installed quarantined inspector tile for ${apk.fileName} (${apk.dexCount} DEX, SHA-256 ${apk.sha256.take(10)}…)")
    }

    suspend fun uninstallApp(instanceId: String, packageName: String) {
        dao.uninstallApp(instanceId, packageName)
        fsManager.deleteEntry(instanceId, "/data/app/$packageName")
        fsManager.deleteEntry(instanceId, "/data/user/0/$packageName")
        log(instanceId, "W", "PackageManager", "Uninstalled $packageName and removed its private container data")
    }

    suspend fun removeInspectedApk(apk: InspectedApk) {
        dao.uninstallApp(apk.instanceId, apk.packageHint)
        dao.deleteInspectedApk(apk.id)
        log(apk.instanceId, "I", "ApkQuarantine", "Removed quarantined package ${apk.fileName}")
    }

    suspend fun saveSnapshot(instance: VirtualInstance, label: String) {
        val apps = dao.getAppsSync(instance.id)
        val bytes = fsManager.getInstanceSizeBytes(instance.id)
        val snap = VmSnapshot(
            id = "snap_${UUID.randomUUID().toString().take(8)}",
            instanceId = instance.id,
            label = label.trim().ifEmpty { "Snapshot ${System.currentTimeMillis() % 1000}" },
            appCount = apps.size,
            fsBytes = bytes,
            androidVersion = instance.androidVersion
        )
        dao.insertSnapshot(snap)
        postNotification(instance.id, "Snapshot Saved", "Checkpoint '${snap.label}' recorded.", "SnapshotMgr", "#38BDF8")
        log(instance.id, "S", "SnapshotMgr", "Saved snapshot '${snap.label}' (${apps.size} apps)")
    }

    suspend fun deleteSnapshot(id: String) = dao.deleteSnapshot(id)

    suspend fun postNotification(
        instanceId: String,
        title: String,
        body: String,
        sourceApp: String,
        accentHex: String = "#3DDC84"
    ) {
        dao.insertNotification(
            VirtualNotification(
                instanceId = instanceId,
                title = title,
                body = body,
                sourceApp = sourceApp,
                accentHex = accentHex
            )
        )
    }

    suspend fun dismissNotification(id: Long) = dao.deleteNotification(id)
    suspend fun clearNotifications(instanceId: String) = dao.clearNotifications(instanceId)

    suspend fun upsertNote(note: VirtualNote) = dao.upsertNote(note)
    suspend fun deleteNote(id: Long) = dao.deleteNote(id)
    suspend fun addBookmark(bookmark: VirtualBookmark) = dao.insertBookmark(bookmark)
    suspend fun deleteBookmark(id: Long) = dao.deleteBookmark(id)
    suspend fun upsertTask(task: VirtualTask) = dao.upsertTask(task)
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)
    suspend fun upsertHabit(habit: VirtualHabit) = dao.upsertHabit(habit)
    suspend fun deleteHabit(id: Long) = dao.deleteHabit(id)
    suspend fun clearLogs(instanceId: String) = dao.clearLogs(instanceId)

    suspend fun listFs(instanceId: String, path: String): List<FsEntry> = fsManager.listDirectory(instanceId, path)
    suspend fun readFs(instanceId: String, path: String): String = fsManager.readTextFile(instanceId, path)
    suspend fun writeFs(instanceId: String, path: String, content: String) = fsManager.writeTextFile(instanceId, path, content)
    suspend fun mkdirFs(instanceId: String, path: String) = fsManager.createDirectory(instanceId, path)
    suspend fun deleteFs(instanceId: String, path: String) = fsManager.deleteEntry(instanceId, path)
    suspend fun importPicture(instanceId: String, uri: Uri): FsEntry = fsManager.importImageToPictures(instanceId, uri)
    suspend fun listPictures(instanceId: String): List<FsEntry> = fsManager.listPictures(instanceId)
    suspend fun getFolderUsage(instanceId: String): Map<String, Long> = fsManager.getFolderUsageMap(instanceId)

    suspend fun runShell(
        command: String,
        cwd: String,
        instance: VirtualInstance,
        installedApps: List<InstalledApp>
    ): ShellResult = shellEngine.execute(command, cwd, instance, installedApps)

    suspend fun collectTelemetry(instanceId: String?): TelemetrySnapshot {
        val rt = Runtime.getRuntime()
        val total = rt.totalMemory() / (1024L * 1024L)
        val free = rt.freeMemory() / (1024L * 1024L)
        val max = rt.maxMemory() / (1024L * 1024L)
        val activeBytes = if (instanceId != null) fsManager.getInstanceSizeBytes(instanceId) else 0L
        val allBytes = fsManager.getTotalStorageBytes()
        return TelemetrySnapshot(
            hostFreeMemMb = free,
            hostTotalMemMb = total,
            hostUsedMemMb = (total - free).coerceAtLeast(0L),
            hostMaxMemMb = max,
            activeInstanceFsBytes = activeBytes,
            totalAllInstancesBytes = allBytes
        )
    }

    suspend fun log(instanceId: String, level: String, tag: String, message: String) {
        dao.insertLog(LogEntry(instanceId = instanceId, level = level, tag = tag, message = message))
    }

    private fun CatalogApp.toEntity(instanceId: String, isSystem: Boolean): InstalledApp = InstalledApp(
        instanceId = instanceId,
        packageName = packageName,
        appName = appName,
        versionName = versionName,
        category = category,
        runtimeType = runtimeType,
        iconKey = iconKey,
        accentHex = accentHex,
        isSystemApp = isSystem,
        sizeKb = sizeKb,
        htmlSource = htmlSource
    )
}
