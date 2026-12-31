package com.example.data.model

enum class StudioTab(val label: String) {
    INSTANCES("Instances"),
    EMULATOR("Emulator"),
    PACKAGES("Packages"),
    MONITOR("Monitor")
}

enum class StudioThemeMode(val label: String) {
    DARK_GLASS("Obsidian Glass"),
    LIGHT_GLASS("Frost Glass"),
    DYNAMIC("Material You")
}

enum class DisplayPreset(val key: String, val label: String, val maxWidthDp: Int, val aspectRatio: Float) {
    PHONE("PHONE", "Phone", 410, 9f / 18.5f),
    FOLDABLE("FOLDABLE", "Foldable", 620, 4f / 4.4f),
    TABLET("TABLET", "Tablet", 860, 16f / 11f);

    companion object {
        fun fromKey(key: String): DisplayPreset = entries.firstOrNull { it.key == key } ?: PHONE
    }
}

sealed interface PendingPackageInstall {
    data class ApkPackage(val apk: InspectedApk) : PendingPackageInstall
    data class HtmlBundle(
        val name: String,
        val packageName: String,
        val htmlSource: String,
        val fileSizeBytes: Long
    ) : PendingPackageInstall
    data class StoreCatalog(val app: CatalogApp) : PendingPackageInstall
}

data class FsEntry(
    val name: String,
    val absolutePath: String,
    val virtualPath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long
)

data class TelemetrySnapshot(
    val hostFreeMemMb: Long = 0L,
    val hostTotalMemMb: Long = 0L,
    val hostUsedMemMb: Long = 0L,
    val hostMaxMemMb: Long = 0L,
    val activeInstanceFsBytes: Long = 0L,
    val totalAllInstancesBytes: Long = 0L,
    val cpuCoresAvailable: Int = Runtime.getRuntime().availableProcessors()
)

sealed interface VirtualUiState {
    data object Loading : VirtualUiState
    data class Ready(val message: String? = null) : VirtualUiState
    data class Error(val error: String) : VirtualUiState
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(java.util.Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(java.util.Locale.US, "%.2f MB", mb)
    val gb = mb / 1024.0
    return String.format(java.util.Locale.US, "%.2f GB", gb)
}

fun formatShortTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US)
    return sdf.format(java.util.Date(timestamp))
}

fun formatClockTime(timestamp: Long = System.currentTimeMillis()): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US)
    return sdf.format(java.util.Date(timestamp))
}

fun formatDateLine(timestamp: Long = System.currentTimeMillis()): String {
    val sdf = java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.US)
    return sdf.format(java.util.Date(timestamp))
}
