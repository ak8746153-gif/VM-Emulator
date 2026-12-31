package com.example.ui.vm

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppCatalog
import com.example.data.model.CatalogApp
import com.example.data.model.FsEntry
import com.example.data.model.InspectedApk
import com.example.data.model.InstalledApp
import com.example.data.model.LogEntry
import com.example.data.model.PendingPackageInstall
import com.example.data.model.StudioTab
import com.example.data.model.StudioThemeMode
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.VirtualBookmark
import com.example.data.model.VirtualHabit
import com.example.data.model.VirtualInstance
import com.example.data.model.VirtualNote
import com.example.data.model.VirtualNotification
import com.example.data.model.VirtualTask
import com.example.data.model.VmSnapshot
import com.example.data.repository.VirtualRepo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShellLine(
    val text: String,
    val isCommand: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class IsoDroidViewModel(private val repo: VirtualRepo) : ViewModel() {

    private val _selectedTab = MutableStateFlow(StudioTab.INSTANCES)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    private val _themeMode = MutableStateFlow(StudioThemeMode.DARK_GLASS)
    val themeMode: StateFlow<StudioThemeMode> = _themeMode.asStateFlow()

    private val _activeInstanceId = MutableStateFlow<String?>(null)
    val activeInstanceId: StateFlow<String?> = _activeInstanceId.asStateFlow()

    val instances: StateFlow<List<VirtualInstance>> = repo.observeInstances()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeInstance: StateFlow<VirtualInstance?> = combine(instances, _activeInstanceId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val installedApps: StateFlow<List<InstalledApp>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeApps(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inspectedApks: StateFlow<List<InspectedApk>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeInspectedApks(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<VirtualNotification>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeNotifications(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<VirtualNote>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeNotes(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<VirtualBookmark>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeBookmarks(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<VirtualTask>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeTasks(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<VirtualHabit>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeHabits(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val snapshots: StateFlow<List<VmSnapshot>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeSnapshots(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<LogEntry>> = activeInstance
        .flatMapLatest { inst -> if (inst == null) flowOf(emptyList()) else repo.observeLogs(inst.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val browserDownloads: StateFlow<List<com.example.data.engine.BrowserDownload>> = combine(
        repo.downloadManager.downloads,
        activeInstance
    ) { all, inst ->
        if (inst == null) emptyList() else all.filter { it.instanceId == inst.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Package Installer wizard state
    private val _pendingInstall = MutableStateFlow<PendingPackageInstall?>(null)
    val pendingInstall: StateFlow<PendingPackageInstall?> = _pendingInstall.asStateFlow()

    // Emulator UI runtime state
    private val _isBooting = MutableStateFlow(false)
    val isBooting: StateFlow<Boolean> = _isBooting.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _bootStepText = MutableStateFlow("Initializing container jail...")
    val bootStepText: StateFlow<String> = _bootStepText.asStateFlow()

    private val _bootProgress = MutableStateFlow(0f)
    val bootProgress: StateFlow<Float> = _bootProgress.asStateFlow()

    private val _openAppPackage = MutableStateFlow<String?>(null)
    val openAppPackage: StateFlow<String?> = _openAppPackage.asStateFlow()

    private val _recentsPackages = MutableStateFlow<List<String>>(emptyList())
    val recentsPackages: StateFlow<List<String>> = _recentsPackages.asStateFlow()

    private val _showRecents = MutableStateFlow(false)
    val showRecents: StateFlow<Boolean> = _showRecents.asStateFlow()

    private val _showAppDrawer = MutableStateFlow(false)
    val showAppDrawer: StateFlow<Boolean> = _showAppDrawer.asStateFlow()

    private val _showShade = MutableStateFlow(false)
    val showShade: StateFlow<Boolean> = _showShade.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Filesystem & Media Vault state
    private val _fsPath = MutableStateFlow("/")
    val fsPath: StateFlow<String> = _fsPath.asStateFlow()

    private val _fsEntries = MutableStateFlow<List<FsEntry>>(emptyList())
    val fsEntries: StateFlow<List<FsEntry>> = _fsEntries.asStateFlow()

    private val _folderUsage = MutableStateFlow<Map<String, Long>>(emptyMap())
    val folderUsage: StateFlow<Map<String, Long>> = _folderUsage.asStateFlow()

    private val _vaultPictures = MutableStateFlow<List<FsEntry>>(emptyList())
    val vaultPictures: StateFlow<List<FsEntry>> = _vaultPictures.asStateFlow()

    private val _openedFilePath = MutableStateFlow<String?>(null)
    val openedFilePath: StateFlow<String?> = _openedFilePath.asStateFlow()

    private val _openedFileContent = MutableStateFlow("")
    val openedFileContent: StateFlow<String> = _openedFileContent.asStateFlow()

    // IsoShell state
    private val _shellCwd = MutableStateFlow("/sdcard")
    val shellCwd: StateFlow<String> = _shellCwd.asStateFlow()

    private val _shellLines = MutableStateFlow(
        listOf(
            ShellLine("IsoShell 2.0 — isolated sandbox container shell"),
            ShellLine("Type 'help' to list available commands.")
        )
    )
    val shellLines: StateFlow<List<ShellLine>> = _shellLines.asStateFlow()

    // Telemetry
    private val _telemetry = MutableStateFlow(TelemetrySnapshot())
    val telemetry: StateFlow<TelemetrySnapshot> = _telemetry.asStateFlow()

    init {
        viewModelScope.launch {
            val seeded = repo.ensureSeeded()
            if (seeded != null) {
                _activeInstanceId.value = seeded.id
            }
            refreshTelemetry()
        }
        viewModelScope.launch {
            activeInstance.collect { inst ->
                if (inst != null) {
                    if (_activeInstanceId.value == null) _activeInstanceId.value = inst.id
                    loadDirectory("/")
                    refreshVaultPictures()
                    refreshTelemetry()
                }
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
        if (tab == StudioTab.MONITOR) refreshTelemetry()
    }

    fun cycleThemeMode() {
        val entries = StudioThemeMode.entries
        val next = entries[(entries.indexOf(_themeMode.value) + 1) % entries.size]
        _themeMode.value = next
        postToast("Theme: ${next.label}")
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun selectInstance(instance: VirtualInstance, openEmulator: Boolean = false) {
        if (_activeInstanceId.value != instance.id) {
            _activeInstanceId.value = instance.id
            _openAppPackage.value = null
            _recentsPackages.value = emptyList()
            _showRecents.value = false
            _showAppDrawer.value = false
            _showShade.value = false
            _isLocked.value = false
            _shellCwd.value = "/sdcard"
            _shellLines.value = listOf(
                ShellLine("Switched container -> ${instance.name} (${instance.id})"),
                ShellLine("Host access is blocked. Type 'help' for commands.")
            )
            _openedFilePath.value = null
        }
        if (openEmulator) {
            _selectedTab.value = StudioTab.EMULATOR
            if (!instance.isRunning) bootActiveInstance(instance)
        }
    }

    fun bootActiveInstance(target: VirtualInstance? = activeInstance.value) {
        val inst = target ?: return
        viewModelScope.launch {
            _activeInstanceId.value = inst.id
            _selectedTab.value = StudioTab.EMULATOR
            _openAppPackage.value = null
            _showRecents.value = false
            _showAppDrawer.value = false
            _showShade.value = false
            _isBooting.value = true
            val steps = listOf(
                0.18f to "Mounting jailed rootfs (${inst.id})...",
                0.42f to "Starting isolated zygote & runtime...",
                0.68f to "Binding ${inst.displayPreset} display (${inst.screenDpi} dpi)...",
                0.88f to "Starting PackageManager & Notification Service...",
                1.0f to "Sandbox ready — enforcing isolation."
            )
            for ((p, text) in steps) {
                _bootProgress.value = p
                _bootStepText.value = text
                delay(170)
            }
            repo.markBooted(inst)
            _isBooting.value = false
            _isLocked.value = inst.lockScreenEnabled
            refreshTelemetry()
        }
    }

    fun unlockVirtualDevice() {
        _isLocked.value = false
    }

    fun lockVirtualDevice() {
        _showShade.value = false
        _showAppDrawer.value = false
        _showRecents.value = false
        _isLocked.value = true
    }

    fun stopActiveInstance(target: VirtualInstance? = activeInstance.value) {
        val inst = target ?: return
        viewModelScope.launch {
            repo.markStopped(inst)
            _openAppPackage.value = null
            _recentsPackages.value = emptyList()
            _showRecents.value = false
            _isLocked.value = false
            postToast("${inst.name} suspended")
        }
    }

    fun createInstance(
        name: String,
        profileIndex: Int,
        deviceProfile: String,
        ramLimitMb: Int,
        cpuCores: Int,
        screenDpi: Int,
        wallpaperKey: String,
        displayPreset: String
    ) {
        val (ver, api, fp) = AppCatalog.androidProfiles.getOrElse(profileIndex) { AppCatalog.androidProfiles[1] }
        viewModelScope.launch {
            val inst = repo.createInstance(
                name = name,
                androidVersion = ver,
                apiLevel = api,
                buildFingerprint = fp,
                deviceProfile = deviceProfile,
                ramLimitMb = ramLimitMb,
                cpuCores = cpuCores,
                screenDpi = screenDpi,
                wallpaperKey = wallpaperKey,
                displayPreset = displayPreset,
                starterStorePkgs = listOf("io.sandbox.tasks")
            )
            _activeInstanceId.value = inst.id
            refreshTelemetry()
            postToast("Created ${inst.name}")
        }
    }

    fun cloneInstance(source: VirtualInstance) {
        viewModelScope.launch {
            val cloned = repo.cloneInstance(source)
            refreshTelemetry()
            postToast("Cloned to ${cloned.name}")
        }
    }

    fun deleteInstance(instance: VirtualInstance) {
        viewModelScope.launch {
            repo.deleteInstance(instance.id)
            if (_activeInstanceId.value == instance.id) {
                _activeInstanceId.value = null
                _openAppPackage.value = null
            }
            refreshTelemetry()
            postToast("Deleted ${instance.name}")
        }
    }

    fun updateInstance(instance: VirtualInstance) {
        viewModelScope.launch {
            repo.updateInstance(instance)
            refreshTelemetry()
        }
    }

    fun wipeActiveInstance() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.wipeInstanceData(inst)
            _openAppPackage.value = null
            _recentsPackages.value = emptyList()
            loadDirectory("/")
            refreshVaultPictures()
            refreshTelemetry()
            postToast("${inst.name} reset to clean state")
        }
    }

    // Virtual OS navigation
    fun launchVirtualApp(packageName: String) {
        _isLocked.value = false
        _showAppDrawer.value = false
        _showShade.value = false
        _showRecents.value = false
        _openAppPackage.value = packageName
        val current = _recentsPackages.value.toMutableList()
        current.remove(packageName)
        current.add(0, packageName)
        _recentsPackages.value = current.take(8)
        if (packageName == "com.isodroid.vault") refreshVaultPictures()
        if (packageName == "com.isodroid.files") loadDirectory(_fsPath.value)
        activeInstance.value?.let { inst ->
            viewModelScope.launch {
                repo.log(inst.id, "D", "ActivityTaskMgr", "Launched $packageName inside isolated frame")
            }
        }
    }

    fun pressVirtualHome() {
        _openAppPackage.value = null
        _showRecents.value = false
        _showAppDrawer.value = false
        _showShade.value = false
    }

    fun pressVirtualBack() {
        when {
            _isLocked.value -> Unit
            _showShade.value -> _showShade.value = false
            _showAppDrawer.value -> _showAppDrawer.value = false
            _showRecents.value -> _showRecents.value = false
            _openAppPackage.value == "com.isodroid.files" && _openedFilePath.value != null -> {
                _openedFilePath.value = null
            }
            _openAppPackage.value == "com.isodroid.files" && _fsPath.value != "/" -> {
                val parent = _fsPath.value.substringBeforeLast("/").ifEmpty { "/" }
                loadDirectory(parent)
            }
            _openAppPackage.value != null -> _openAppPackage.value = null
            else -> _selectedTab.value = StudioTab.INSTANCES
        }
    }

    fun toggleRecents() {
        _showShade.value = false
        _showAppDrawer.value = false
        _showRecents.value = !_showRecents.value
    }

    fun closeRecentApp(packageName: String) {
        _recentsPackages.value = _recentsPackages.value - packageName
        if (_openAppPackage.value == packageName) _openAppPackage.value = null
    }

    fun clearAllRecents() {
        _recentsPackages.value = emptyList()
        _openAppPackage.value = null
        _showRecents.value = false
    }

    fun setShowAppDrawer(show: Boolean) {
        _showShade.value = false
        _showRecents.value = false
        _showAppDrawer.value = show
    }

    fun setShowShade(show: Boolean) {
        _showAppDrawer.value = false
        _showRecents.value = false
        _showShade.value = show
    }

    // Notifications
    fun dismissNotification(id: Long) = viewModelScope.launch { repo.dismissNotification(id) }
    fun clearNotifications() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch { repo.clearNotifications(inst.id) }
    }

    // Package Installer wizard
    fun promptInstallCatalogApp(app: CatalogApp) {
        _pendingInstall.value = PendingPackageInstall.StoreCatalog(app)
    }

    fun openDocumentForInstaller(uri: Uri) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            val result = repo.parseDocumentForInstaller(uri, inst.id)
            result.onSuccess { pending ->
                _pendingInstall.value = pending
            }.onFailure { err ->
                postToast("Could not parse package: ${err.message}")
            }
        }
    }

    fun dismissPendingInstall() {
        _pendingInstall.value = null
    }

    fun confirmPendingInstall() {
        val pending = _pendingInstall.value ?: return
        val inst = activeInstance.value ?: return
        _pendingInstall.value = null
        viewModelScope.launch {
            when (pending) {
                is PendingPackageInstall.ApkPackage -> {
                    repo.commitQuarantinedApkInstall(pending.apk)
                    postToast("Added ${pending.apk.fileName} to launcher (quarantined)")
                }
                is PendingPackageInstall.HtmlBundle -> {
                    repo.installCustomHtmlApp(inst.id, pending.name, pending.packageName, pending.htmlSource, "#F59E0B")
                    postToast("Installed ${pending.name} into WebBox runtime")
                }
                is PendingPackageInstall.StoreCatalog -> {
                    repo.installCatalogApp(inst.id, pending.app)
                    postToast("Installed ${pending.app.appName}")
                }
            }
            refreshTelemetry()
        }
    }

    fun installCatalogAppDirect(app: CatalogApp) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.installCatalogApp(inst.id, app)
            refreshTelemetry()
            postToast("Installed ${app.appName} into ${inst.name}")
        }
    }

    fun installCustomHtmlApp(name: String, packageName: String, html: String, accentHex: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.installCustomHtmlApp(inst.id, name, packageName, html, accentHex)
            refreshTelemetry()
            postToast("Installed web app $name")
        }
    }

    fun uninstallApp(packageName: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.uninstallApp(inst.id, packageName)
            closeRecentApp(packageName)
            refreshTelemetry()
            postToast("Uninstalled $packageName")
        }
    }

    fun deleteInspectedApk(apk: InspectedApk) {
        viewModelScope.launch {
            repo.removeInspectedApk(apk)
            closeRecentApp(apk.packageHint)
            refreshTelemetry()
            postToast("Removed ${apk.fileName}")
        }
    }

    // In-container browser downloads
    fun startBrowserDownload(url: String, contentDisposition: String?, mimeType: String?) {
        val inst = activeInstance.value ?: return
        postToast("Downloading inside ${inst.name}...")
        viewModelScope.launch {
            val result = repo.downloadManager.downloadFile(
                instanceId = inst.id,
                url = url,
                contentDisposition = contentDisposition,
                mimeType = mimeType,
                onComplete = { dl ->
                    repo.postNotification(
                        inst.id,
                        title = "Download Complete",
                        body = "${dl.fileName} saved to /sdcard/Downloads/.",
                        sourceApp = "WebBox",
                        accentHex = "#38BDF8"
                    )
                    repo.log(inst.id, "I", "WebBoxDownload", "Downloaded ${dl.fileName} (${dl.bytesDownloaded} B)")
                }
            )
            refreshTelemetry()
            if (result.status == com.example.data.engine.DownloadStatus.COMPLETED) {
                postToast("Downloaded ${result.fileName}")
            } else if (result.status == com.example.data.engine.DownloadStatus.FAILED) {
                postToast("Download failed: ${result.error}")
            }
        }
    }

    fun openDownloadedFileForInstaller(download: com.example.data.engine.BrowserDownload) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            val file = java.io.File(download.absolutePath)
            val result = repo.parseLocalPackageFile(file, inst.id)
            result.onSuccess { pending ->
                _pendingInstall.value = pending
            }.onFailure { err ->
                postToast("Could not inspect ${download.fileName}: ${err.message}")
            }
        }
    }

    fun deleteBrowserDownload(download: com.example.data.engine.BrowserDownload) {
        repo.downloadManager.removeDownload(download.id)
        refreshTelemetry()
        postToast("Deleted ${download.fileName}")
    }

    // Snapshots
    fun saveSnapshot(label: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.saveSnapshot(inst, label)
            postToast("Snapshot saved")
        }
    }

    fun deleteSnapshot(id: String) = viewModelScope.launch { repo.deleteSnapshot(id) }

    // Notes / Bookmarks / Tasks / Habits
    fun upsertNote(id: Long = 0, title: String, body: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.upsertNote(
                VirtualNote(
                    id = id,
                    instanceId = inst.id,
                    title = title.trim().ifEmpty { "Untitled Note" },
                    body = body,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(id: Long) = viewModelScope.launch { repo.deleteNote(id) }

    fun addBookmark(title: String, url: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.addBookmark(VirtualBookmark(instanceId = inst.id, title = title, url = url))
        }
    }

    fun deleteBookmark(id: Long) = viewModelScope.launch { repo.deleteBookmark(id) }

    fun addTask(title: String) {
        val inst = activeInstance.value ?: return
        if (title.isBlank()) return
        viewModelScope.launch { repo.upsertTask(VirtualTask(instanceId = inst.id, title = title.trim())) }
    }

    fun toggleTask(task: VirtualTask) = viewModelScope.launch { repo.upsertTask(task.copy(isDone = !task.isDone)) }
    fun deleteTask(id: Long) = viewModelScope.launch { repo.deleteTask(id) }

    fun addHabit(name: String, target: Int) {
        val inst = activeInstance.value ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.upsertHabit(VirtualHabit(instanceId = inst.id, name = name.trim(), count = 0, target = target.coerceAtLeast(1)))
        }
    }

    fun incrementHabit(habit: VirtualHabit, delta: Int) = viewModelScope.launch {
        repo.upsertHabit(habit.copy(count = (habit.count + delta).coerceAtLeast(0)))
    }

    fun deleteHabit(id: Long) = viewModelScope.launch { repo.deleteHabit(id) }

    // Media Vault (Photo Picker -> jailed /sdcard/Pictures/)
    fun refreshVaultPictures() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _vaultPictures.value = repo.listPictures(inst.id)
        }
    }

    fun importPictureToVault(uri: Uri) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            runCatching { repo.importPicture(inst.id, uri) }
                .onSuccess {
                    refreshVaultPictures()
                    refreshTelemetry()
                    repo.postNotification(inst.id, "Vault Updated", "Imported image into isolated /sdcard/Pictures/.", "Vault", "#F472B6")
                    postToast("Saved inside container Vault")
                }
                .onFailure { postToast("Import failed: ${it.message}") }
        }
    }

    fun deleteVaultPicture(entry: FsEntry) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.deleteFs(inst.id, entry.virtualPath)
            refreshVaultPictures()
            refreshTelemetry()
        }
    }

    // Filesystem
    fun loadDirectory(path: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            runCatching { repo.listFs(inst.id, path) }
                .onSuccess { list ->
                    _fsPath.value = path
                    _fsEntries.value = list
                    _folderUsage.value = repo.getFolderUsage(inst.id)
                }
        }
    }

    fun openFile(path: String) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            runCatching { repo.readFs(inst.id, path) }
                .onSuccess { content ->
                    _openedFilePath.value = path
                    _openedFileContent.value = content
                }
                .onFailure { postToast("Cannot open file: ${it.message}") }
        }
    }

    fun closeOpenedFile() {
        _openedFilePath.value = null
    }

    fun saveOpenedFile(content: String) {
        val inst = activeInstance.value ?: return
        val path = _openedFilePath.value ?: return
        viewModelScope.launch {
            repo.writeFs(inst.id, path, content)
            _openedFileContent.value = content
            loadDirectory(_fsPath.value)
            refreshTelemetry()
            postToast("Saved $path")
        }
    }

    fun createFolder(name: String) {
        val inst = activeInstance.value ?: return
        if (name.isBlank()) return
        val target = if (_fsPath.value == "/") "/$name" else "${_fsPath.value}/$name"
        viewModelScope.launch {
            repo.mkdirFs(inst.id, target)
            loadDirectory(_fsPath.value)
            refreshTelemetry()
        }
    }

    fun createFile(name: String, content: String) {
        val inst = activeInstance.value ?: return
        if (name.isBlank()) return
        val target = if (_fsPath.value == "/") "/$name" else "${_fsPath.value}/$name"
        viewModelScope.launch {
            repo.writeFs(inst.id, target, content)
            loadDirectory(_fsPath.value)
            refreshTelemetry()
        }
    }

    fun deleteFsEntry(entry: FsEntry) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            repo.deleteFs(inst.id, entry.virtualPath)
            loadDirectory(_fsPath.value)
            refreshVaultPictures()
            refreshTelemetry()
        }
    }

    // Shell
    fun runShellCommand(command: String) {
        val inst = activeInstance.value ?: return
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return
        val promptPrefix = "${inst.name.lowercase().replace(" ", "_")}:${_shellCwd.value}$ $trimmed"
        viewModelScope.launch {
            val res = repo.runShell(trimmed, _shellCwd.value, inst, installedApps.value)
            _shellCwd.value = res.newCwd
            res.notificationToPost?.let { (src, msg) ->
                repo.postNotification(inst.id, "IsoShell Message", msg, src, "#3DDC84")
            }
            if (res.shouldClear) {
                _shellLines.value = emptyList()
            } else {
                val updated = _shellLines.value.toMutableList()
                updated.add(ShellLine(promptPrefix, isCommand = true))
                if (res.output.isNotEmpty()) {
                    res.output.lines().forEach { updated.add(ShellLine(it)) }
                }
                _shellLines.value = updated.takeLast(140)
            }
            loadDirectory(_fsPath.value)
            refreshTelemetry()
        }
    }

    fun clearLogs() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch { repo.clearLogs(inst.id) }
    }

    fun refreshTelemetry() {
        viewModelScope.launch {
            _telemetry.value = repo.collectTelemetry(activeInstance.value?.id)
        }
    }

    class Factory(private val repo: VirtualRepo) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IsoDroidViewModel(repo) as T
        }
    }
}
