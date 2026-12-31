package com.example.data.engine

import android.webkit.URLUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class DownloadStatus {
    DOWNLOADING,
    COMPLETED,
    FAILED
}

data class BrowserDownload(
    val id: String,
    val instanceId: String,
    val fileName: String,
    val url: String,
    val virtualPath: String,
    val absolutePath: String,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = -1L,
    val status: DownloadStatus = DownloadStatus.DOWNLOADING,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isInstallablePackage: Boolean
        get() {
            val lower = fileName.lowercase()
            return lower.endsWith(".apk") || lower.endsWith(".zip") || lower.endsWith(".html") || lower.endsWith(".htm")
        }

    val progressFraction: Float
        get() = if (totalBytes > 0L) (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Downloads HTTPS files directly into the active container's jailed /sdcard/Downloads/ directory
 * with real streaming progress and size safety cap (100 MB).
 */
class BrowserDownloadManager(private val fsManager: VirtualFsManager) {

    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private val _downloads = MutableStateFlow<List<BrowserDownload>>(emptyList())
    val downloads: StateFlow<List<BrowserDownload>> = _downloads.asStateFlow()

    suspend fun downloadFile(
        instanceId: String,
        url: String,
        contentDisposition: String? = null,
        mimeType: String? = null,
        onComplete: suspend (BrowserDownload) -> Unit = {}
    ): BrowserDownload = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val guessed = URLUtil.guessFileName(url, contentDisposition, mimeType)
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .ifBlank { "download_${System.currentTimeMillis()}.apk" }

        val downloadsDir = fsManager.resolveJailedFile(instanceId, "/sdcard/Downloads").apply { mkdirs() }
        val targetFile = uniqueTargetFile(downloadsDir, guessed)
        val virtualPath = fsManager.toVirtualPath(instanceId, targetFile)

        var record = BrowserDownload(
            id = id,
            instanceId = instanceId,
            fileName = targetFile.name,
            url = url,
            virtualPath = virtualPath,
            absolutePath = targetFile.canonicalPath
        )
        upsert(record)

        if (!url.startsWith("https://")) {
            record = record.copy(status = DownloadStatus.FAILED, error = "Only HTTPS downloads are permitted in sandbox")
            upsert(record)
            return@withContext record
        }

        try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 15; IsoDroid) AppleWebKit/537.36 Chrome/128.0 Mobile Safari/537.36")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("HTTP ${resp.code}")
                }
                val body = resp.body ?: error("Empty response body")
                val total = body.contentLength()
                val maxAllowedBytes = 100L * 1024L * 1024L // 100 MB safety cap

                var downloaded = 0L
                var lastReportMs = 0L

                body.byteStream().use { input ->
                    targetFile.outputStream().use { output ->
                        val buf = ByteArray(16 * 1024)
                        var read = input.read(buf)
                        while (read != -1) {
                            downloaded += read
                            if (downloaded > maxAllowedBytes) {
                                error("File exceeds 100 MB container download limit")
                            }
                            output.write(buf, 0, read)
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs > 180L) {
                                lastReportMs = now
                                record = record.copy(bytesDownloaded = downloaded, totalBytes = total)
                                upsert(record)
                            }
                            read = input.read(buf)
                        }
                    }
                }

                record = record.copy(
                    bytesDownloaded = downloaded,
                    totalBytes = if (total > 0L) total else downloaded,
                    status = DownloadStatus.COMPLETED
                )
                upsert(record)
                onComplete(record)
            }
        } catch (e: Exception) {
            runCatching { if (targetFile.exists()) targetFile.delete() }
            record = record.copy(status = DownloadStatus.FAILED, error = e.message ?: "Download failed")
            upsert(record)
        }
        record
    }

    fun removeDownload(id: String) {
        val item = _downloads.value.firstOrNull { it.id == id }
        if (item != null) {
            runCatching { File(item.absolutePath).delete() }
        }
        _downloads.value = _downloads.value.filterNot { it.id == id }
    }

    suspend fun syncExistingDownloads(instanceId: String) = withContext(Dispatchers.IO) {
        val dir = fsManager.resolveJailedFile(instanceId, "/sdcard/Downloads")
        if (!dir.exists()) return@withContext
        val existingPaths = _downloads.value.map { it.absolutePath }.toSet()
        val found = dir.listFiles().orEmpty()
            .filter { it.isFile && it.canonicalPath !in existingPaths }
            .map { file ->
                BrowserDownload(
                    id = "fs_${file.name}_${file.lastModified()}",
                    instanceId = instanceId,
                    fileName = file.name,
                    url = "local://${file.name}",
                    virtualPath = fsManager.toVirtualPath(instanceId, file),
                    absolutePath = file.canonicalPath,
                    bytesDownloaded = file.length(),
                    totalBytes = file.length(),
                    status = DownloadStatus.COMPLETED,
                    createdAt = file.lastModified()
                )
            }
        if (found.isNotEmpty()) {
            _downloads.value = (found + _downloads.value).sortedByDescending { it.createdAt }
        }
    }

    private fun upsert(item: BrowserDownload) {
        val current = _downloads.value.toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx >= 0) current[idx] = item else current.add(0, item)
        _downloads.value = current
    }

    private fun uniqueTargetFile(dir: File, name: String): File {
        var candidate = File(dir, name)
        if (!candidate.exists()) return candidate
        val stem = name.substringBeforeLast(".")
        val ext = name.substringAfterLast(".", "")
        var i = 1
        while (candidate.exists()) {
            candidate = if (ext.isNotEmpty() && name.contains(".")) File(dir, "${stem}_$i.$ext") else File(dir, "${name}_$i")
            i++
        }
        return candidate
    }
}
