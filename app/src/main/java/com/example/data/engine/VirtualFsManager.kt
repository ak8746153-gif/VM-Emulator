package com.example.data.engine

import android.content.Context
import com.example.data.model.FsEntry
import com.example.data.model.VirtualInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Manages the REAL isolated filesystem for each virtual Android instance under:
 *   context.filesDir/virtual_instances/<instanceId>/fs/
 *
 * Every path operation is strictly jailed inside the instance root via canonical path verification
 * so virtual commands and file browser actions cannot escape into the host OS or other instances.
 */
class VirtualFsManager(private val context: Context) {

    private val baseDir: File
        get() = File(context.filesDir, "virtual_instances").apply { if (!exists()) mkdirs() }

    fun getInstanceDir(instanceId: String): File =
        File(baseDir, sanitizeId(instanceId))

    fun getFsRoot(instanceId: String): File =
        File(getInstanceDir(instanceId), "fs").apply { if (!exists()) mkdirs() }

    fun getQuarantineDir(instanceId: String): File =
        File(getInstanceDir(instanceId), "quarantine").apply { if (!exists()) mkdirs() }

    private fun sanitizeId(id: String): String =
        id.replace(Regex("[^a-zA-Z0-9_-]"), "_")

    /**
     * Resolves a virtual path (e.g. "/sdcard/Documents/hello.txt") strictly inside the instance fs root.
     * Throws SecurityException if the resolved canonical path escapes the container jail.
     */
    fun resolveJailedFile(instanceId: String, virtualPath: String): File {
        val root = getFsRoot(instanceId).canonicalFile
        val normalized = virtualPath.trim().removePrefix("/")
        val target = if (normalized.isEmpty()) root else File(root, normalized).canonicalFile
        if (target.path != root.path && !target.path.startsWith(root.path + File.separator)) {
            throw SecurityException("Sandbox jail violation: path escapes container root")
        }
        return target
    }

    fun toVirtualPath(instanceId: String, file: File): String {
        val root = getFsRoot(instanceId).canonicalFile
        val canon = file.canonicalFile
        if (canon.path == root.path) return "/"
        return "/" + canon.path.removePrefix(root.path + File.separator).replace(File.separatorChar, '/')
    }

    suspend fun provisionInstanceFs(instance: VirtualInstance) = withContext(Dispatchers.IO) {
        val root = getFsRoot(instance.id)
        val dirs = listOf(
            "system/bin",
            "system/etc",
            "data/app",
            "data/user/0",
            "sdcard/Documents",
            "sdcard/Downloads",
            "sdcard/Pictures",
            "sdcard/DCIM",
            "proc",
            "tmp"
        )
        dirs.forEach { File(root, it).mkdirs() }

        val buildProp = buildString {
            appendLine("# IsoDroid Isolated Virtual Container")
            appendLine("ro.build.version.release=${instance.androidVersion}")
            appendLine("ro.build.version.sdk=${instance.apiLevel}")
            appendLine("ro.build.fingerprint=${instance.buildFingerprint}")
            appendLine("ro.product.model=${instance.deviceProfile}")
            appendLine("ro.isodroid.container.id=${instance.id}")
            appendLine("ro.isodroid.ram.limit_mb=${instance.ramLimitMb}")
            appendLine("ro.isodroid.cpu.cores=${instance.cpuCores}")
            appendLine("ro.isodroid.sf.lcd_density=${instance.screenDpi}")
            appendLine("ro.isodroid.sandbox.jail=enforcing")
        }
        File(root, "system/build.prop").writeText(buildProp)

        val readme = """
            Welcome to ${instance.name} (${instance.androidVersion})
            ------------------------------------------------
            This filesystem is isolated inside IsoDroid's private container storage.
            Host Android files and other virtual instances cannot access this directory.

            Try opening IsoShell and running:
              ls /sdcard/Documents
              cat /system/build.prop
              pm list packages
              df -h
        """.trimIndent()
        val readmeFile = File(root, "sdcard/Documents/README.txt")
        if (!readmeFile.exists()) readmeFile.writeText(readme)

        val procVersion = File(root, "proc/version")
        procVersion.writeText(
            "IsoDroid Virtual Sandbox 1.0 (Android ${instance.androidVersion} / API ${instance.apiLevel}) " +
                "container=${instance.id} jail=strict\n"
        )

        getQuarantineDir(instance.id)
    }

    suspend fun listDirectory(instanceId: String, virtualPath: String): List<FsEntry> =
        withContext(Dispatchers.IO) {
            val dir = resolveJailedFile(instanceId, virtualPath)
            if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()
            dir.listFiles().orEmpty()
                .map { child ->
                    FsEntry(
                        name = child.name,
                        absolutePath = child.canonicalPath,
                        virtualPath = toVirtualPath(instanceId, child),
                        isDirectory = child.isDirectory,
                        sizeBytes = if (child.isDirectory) 0L else child.length(),
                        lastModified = child.lastModified()
                    )
                }
                .sortedWith(compareByDescending<FsEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
        }

    suspend fun readTextFile(instanceId: String, virtualPath: String, maxBytes: Int = 32_768): String =
        withContext(Dispatchers.IO) {
            val file = resolveJailedFile(instanceId, virtualPath)
            if (!file.exists()) error("File not found: $virtualPath")
            if (file.isDirectory) error("Is a directory: $virtualPath")
            if (file.length() > maxBytes) {
                file.inputStream().use { input ->
                    val buf = ByteArray(maxBytes)
                    val read = input.read(buf)
                    String(buf, 0, read.coerceAtLeast(0)) + "\n... [truncated]"
                }
            } else {
                file.readText()
            }
        }

    suspend fun writeTextFile(instanceId: String, virtualPath: String, content: String) =
        withContext(Dispatchers.IO) {
            val file = resolveJailedFile(instanceId, virtualPath)
            file.parentFile?.mkdirs()
            file.writeText(content)
        }

    suspend fun createDirectory(instanceId: String, virtualPath: String): Boolean =
        withContext(Dispatchers.IO) {
            val dir = resolveJailedFile(instanceId, virtualPath)
            dir.mkdirs() || dir.isDirectory
        }

    suspend fun deleteEntry(instanceId: String, virtualPath: String): Boolean =
        withContext(Dispatchers.IO) {
            if (virtualPath == "/" || virtualPath.isBlank()) return@withContext false
            val target = resolveJailedFile(instanceId, virtualPath)
            if (!target.exists()) return@withContext false
            target.deleteRecursively()
        }

    suspend fun getInstanceSizeBytes(instanceId: String): Long = withContext(Dispatchers.IO) {
        val dir = getInstanceDir(instanceId)
        if (!dir.exists()) return@withContext 0L
        dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun getTotalStorageBytes(): Long = withContext(Dispatchers.IO) {
        if (!baseDir.exists()) return@withContext 0L
        baseDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun cloneInstanceFs(sourceId: String, targetId: String) = withContext(Dispatchers.IO) {
        val src = getInstanceDir(sourceId)
        val dst = getInstanceDir(targetId)
        if (src.exists()) {
            src.copyRecursively(dst, overwrite = true)
        }
    }

    suspend fun wipeInstanceFs(instance: VirtualInstance) = withContext(Dispatchers.IO) {
        val dir = getInstanceDir(instance.id)
        if (dir.exists()) dir.deleteRecursively()
        provisionInstanceFs(instance)
    }

    suspend fun importImageToPictures(instanceId: String, uri: android.net.Uri): FsEntry =
        withContext(Dispatchers.IO) {
            val picsDir = resolveJailedFile(instanceId, "/sdcard/Pictures").apply { mkdirs() }
            val fileName = "img_${System.currentTimeMillis()}.jpg"
            val dest = File(picsDir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Could not read selected image")
            FsEntry(
                name = dest.name,
                absolutePath = dest.canonicalPath,
                virtualPath = toVirtualPath(instanceId, dest),
                isDirectory = false,
                sizeBytes = dest.length(),
                lastModified = dest.lastModified()
            )
        }

    suspend fun listPictures(instanceId: String): List<FsEntry> = withContext(Dispatchers.IO) {
        val picsDir = resolveJailedFile(instanceId, "/sdcard/Pictures")
        if (!picsDir.exists()) return@withContext emptyList()
        picsDir.listFiles().orEmpty()
            .filter { it.isFile }
            .sortedByDescending { it.lastModified() }
            .map { file ->
                FsEntry(
                    name = file.name,
                    absolutePath = file.canonicalPath,
                    virtualPath = toVirtualPath(instanceId, file),
                    isDirectory = false,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified()
                )
            }
    }

    suspend fun getFolderUsageMap(instanceId: String): Map<String, Long> = withContext(Dispatchers.IO) {
        val root = getFsRoot(instanceId)
        val result = linkedMapOf<String, Long>()
        root.listFiles().orEmpty().filter { it.isDirectory }.sortedBy { it.name }.forEach { dir ->
            val bytes = dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
            result["/${dir.name}"] = bytes
        }
        result
    }

    suspend fun deleteInstanceFs(instanceId: String) = withContext(Dispatchers.IO) {
        val dir = getInstanceDir(instanceId)
        if (dir.exists()) dir.deleteRecursively()
    }
}
