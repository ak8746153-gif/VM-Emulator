package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "virtual_instances")
data class VirtualInstance(
    @PrimaryKey val id: String,
    val name: String,
    val androidVersion: String,
    val apiLevel: Int,
    val buildFingerprint: String,
    val deviceProfile: String,
    val ramLimitMb: Int,
    val cpuCores: Int,
    val screenDpi: Int,
    val wallpaperKey: String,
    val isRunning: Boolean = false,
    val wifiEnabled: Boolean = true,
    val airplaneMode: Boolean = false,
    val guestDarkTheme: Boolean = true,
    val isolateClipboard: Boolean = true,
    val displayPreset: String = "PHONE", // "PHONE", "FOLDABLE", "TABLET"
    val virtualBrightness: Float = 0.92f,
    val lockScreenEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastBootedAt: Long = 0L
)

@Entity(
    tableName = "installed_apps",
    indices = [Index(value = ["instanceId", "packageName"], unique = true)]
)
data class InstalledApp(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val packageName: String,
    val appName: String,
    val versionName: String,
    val category: String,
    val runtimeType: String, // "SYSTEM", "LOCAL_NATIVE", "HTML5_SANDBOX", "APK_QUARANTINE"
    val iconKey: String,
    val accentHex: String,
    val isSystemApp: Boolean = false,
    val sizeKb: Long = 1024,
    val htmlSource: String? = null,
    val launchUrl: String? = null,
    val quarantinedApkId: String? = null,
    val installedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inspected_apks")
data class InspectedApk(
    @PrimaryKey val id: String,
    val instanceId: String,
    val fileName: String,
    val packageHint: String,
    val fileSizeBytes: Long,
    val sha256: String,
    val dexCount: Int,
    val entryCount: Int,
    val nativeAbis: String, // comma separated e.g. "arm64-v8a,armeabi-v7a"
    val hasManifest: Boolean,
    val manifestBytes: Int,
    val hasResourcesArsc: Boolean,
    val hasSignature: Boolean,
    val assetCount: Int,
    val topEntries: String, // newline separated "path|sizeBytes"
    val quarantineStatus: String, // "QUARANTINED_STATIC"
    val isInstalledOnLauncher: Boolean = false,
    val importedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "virtual_notifications",
    indices = [Index(value = ["instanceId"])]
)
data class VirtualNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val title: String,
    val body: String,
    val sourceApp: String,
    val accentHex: String = "#3DDC84",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "virtual_notes",
    indices = [Index(value = ["instanceId"])]
)
data class VirtualNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val title: String,
    val body: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "virtual_bookmarks",
    indices = [Index(value = ["instanceId"])]
)
data class VirtualBookmark(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val title: String,
    val url: String
)

@Entity(
    tableName = "virtual_tasks",
    indices = [Index(value = ["instanceId"])]
)
data class VirtualTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val title: String,
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "virtual_habits",
    indices = [Index(value = ["instanceId"])]
)
data class VirtualHabit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val name: String,
    val count: Int = 0,
    val target: Int = 8
)

@Entity(
    tableName = "vm_snapshots",
    indices = [Index(value = ["instanceId"])]
)
data class VmSnapshot(
    @PrimaryKey val id: String,
    val instanceId: String,
    val label: String,
    val appCount: Int,
    val fsBytes: Long,
    val androidVersion: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "vm_logs",
    indices = [Index(value = ["instanceId"])]
)
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val instanceId: String,
    val level: String, // "I", "D", "W", "S"
    val tag: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
