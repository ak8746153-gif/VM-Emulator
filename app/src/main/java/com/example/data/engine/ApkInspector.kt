package com.example.data.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.model.InspectedApk
import com.example.data.model.PendingPackageInstall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.InputStream
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream

/**
 * Policy-compliant static APK / archive / HTML5 bundle inspector.
 * Uses Android's zero-permission Storage Access Framework (SAF) stream or container-jailed
 * files under /sdcard/Downloads/.
 * Does NOT dynamically load or execute external .dex, .jar, or .so binaries.
 */
object ApkInspector {

    suspend fun parseDocumentUri(
        context: Context,
        uri: Uri,
        instanceId: String
    ): Result<PendingPackageInstall> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = resolveDisplayName(context, uri) ?: "package_${System.currentTimeMillis()}.apk"
            val lower = fileName.lowercase()
            if (lower.endsWith(".html") || lower.endsWith(".htm")) {
                val content = context.contentResolver.openInputStream(uri)?.use { input ->
                    String(input.readBytes().take(256 * 1024).toByteArray(), Charsets.UTF_8)
                } ?: error("Could not read HTML file")
                return@runCatching buildHtmlBundle(fileName, content)
            }
            val knownSize = resolveFileSize(context, uri)
            val apk = context.contentResolver.openInputStream(uri)?.use { raw ->
                inspectArchiveStream(raw, instanceId, fileName, knownSize)
            } ?: error("Could not open selected file stream")
            PendingPackageInstall.ApkPackage(apk)
        }
    }

    suspend fun parseLocalFile(
        file: File,
        instanceId: String
    ): Result<PendingPackageInstall> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists()) error("Downloaded file no longer exists")
            val lower = file.name.lowercase()
            if (lower.endsWith(".html") || lower.endsWith(".htm")) {
                val content = file.inputStream().use { input ->
                    String(input.readBytes().take(256 * 1024).toByteArray(), Charsets.UTF_8)
                }
                return@runCatching buildHtmlBundle(file.name, content)
            }
            val apk = file.inputStream().use { raw ->
                inspectArchiveStream(raw, instanceId, file.name, file.length())
            }
            PendingPackageInstall.ApkPackage(apk)
        }
    }

    suspend fun inspectUri(
        context: Context,
        uri: Uri,
        instanceId: String
    ): Result<InspectedApk> = withContext(Dispatchers.IO) {
        runCatching {
            val fileName = resolveDisplayName(context, uri) ?: "package_${System.currentTimeMillis()}.apk"
            val knownSize = resolveFileSize(context, uri)
            context.contentResolver.openInputStream(uri)?.use { raw ->
                inspectArchiveStream(raw, instanceId, fileName, knownSize)
            } ?: error("Could not open selected file stream")
        }
    }

    private fun buildHtmlBundle(fileName: String, content: String): PendingPackageInstall.HtmlBundle {
        val baseName = fileName.substringBeforeLast(".").replace('_', ' ').replace('-', ' ')
            .ifBlank { "Imported WebApp" }
        val cleanPkg = "io.webapp." + fileName.substringBeforeLast(".")
            .lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "app" }
        return PendingPackageInstall.HtmlBundle(
            name = baseName.replaceFirstChar { it.uppercase() },
            packageName = cleanPkg,
            htmlSource = content,
            fileSizeBytes = content.toByteArray().size.toLong()
        )
    }

    private fun inspectArchiveStream(
        raw: InputStream,
        instanceId: String,
        fileName: String,
        knownFileSize: Long
    ): InspectedApk {
        var totalBytes = 0L
        val digest = MessageDigest.getInstance("SHA-256")
        var dexCount = 0
        var entryCount = 0
        val abis = sortedSetOf<String>()
        var hasManifest = false
        var manifestBytes = 0
        var hasResources = false
        var hasSignature = false
        var assetCount = 0
        val previewEntries = mutableListOf<String>()

        val hashingStream = DigestInputStream(raw, digest)
        ZipInputStream(hashingStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                entryCount++
                val name = entry.name
                val entryBytes = readEntrySize(zis)
                totalBytes += entryBytes
                if (!entry.isDirectory && previewEntries.size < 80) {
                    previewEntries.add("$name|$entryBytes")
                }
                when {
                    name == "AndroidManifest.xml" -> {
                        hasManifest = true
                        manifestBytes = entryBytes
                    }
                    name == "resources.arsc" -> hasResources = true
                    name.endsWith(".dex") -> dexCount++
                    name.startsWith("lib/") && name.endsWith(".so") -> {
                        val parts = name.split("/")
                        if (parts.size >= 2) abis.add(parts[1])
                    }
                    name.startsWith("META-INF/") &&
                        (name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC") || name.endsWith(".SF")) -> {
                        hasSignature = true
                    }
                    name.startsWith("assets/") && !entry.isDirectory -> assetCount++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
            val drainBuf = ByteArray(8192)
            while (hashingStream.read(drainBuf) != -1) {
                // Drain stream for complete SHA-256 hash
            }
        }

        val actualFileSize = knownFileSize.takeIf { it > 0L } ?: totalBytes
        val shaHex = digest.digest().joinToString("") { "%02x".format(it) }
        val cleanHint = fileName
            .substringBeforeLast(".")
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), ".")
            .trim('.')
            .ifEmpty { "imported.package" }

        return InspectedApk(
            id = UUID.randomUUID().toString(),
            instanceId = instanceId,
            fileName = fileName,
            packageHint = if (cleanHint.contains(".")) cleanHint else "quarantine.$cleanHint",
            fileSizeBytes = actualFileSize,
            sha256 = shaHex,
            dexCount = dexCount,
            entryCount = entryCount,
            nativeAbis = if (abis.isEmpty()) "none" else abis.joinToString(", "),
            hasManifest = hasManifest,
            manifestBytes = manifestBytes,
            hasResourcesArsc = hasResources,
            hasSignature = hasSignature,
            assetCount = assetCount,
            topEntries = previewEntries.joinToString("\n"),
            quarantineStatus = "QUARANTINED_STATIC"
        )
    }

    private fun readEntrySize(zis: ZipInputStream): Int {
        val buf = ByteArray(4096)
        var count = 0
        var n = zis.read(buf)
        while (n != -1) {
            count += n
            if (count > 24 * 1024 * 1024) break
            n = zis.read(buf)
        }
        return count
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }

    private fun resolveFileSize(context: Context, uri: Uri): Long {
        return context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else 0L
            } ?: 0L
    }
}
