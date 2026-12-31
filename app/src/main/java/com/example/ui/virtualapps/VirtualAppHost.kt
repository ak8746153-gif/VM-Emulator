package com.example.ui.virtualapps

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.BrowserDownload
import com.example.data.model.CatalogApp
import com.example.data.model.FsEntry
import com.example.data.model.InspectedApk
import com.example.data.model.InstalledApp
import com.example.data.model.VirtualBookmark
import com.example.data.model.VirtualHabit
import com.example.data.model.VirtualInstance
import com.example.data.model.VirtualNote
import com.example.data.model.VirtualTask
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.vm.ShellLine

@Composable
fun VirtualAppHost(
    app: InstalledApp,
    instance: VirtualInstance,
    installedApps: List<InstalledApp>,
    inspectedApks: List<InspectedApk>,
    // Files
    fsPath: String,
    fsEntries: List<FsEntry>,
    openedFilePath: String?,
    openedFileContent: String,
    onLoadDir: (String) -> Unit,
    onOpenFile: (String) -> Unit,
    onCloseFile: () -> Unit,
    onSaveFile: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFile: (String, String) -> Unit,
    onDeleteFs: (FsEntry) -> Unit,
    // Vault
    vaultPictures: List<FsEntry>,
    onImportPicture: (Uri) -> Unit,
    onDeletePicture: (FsEntry) -> Unit,
    // Shell
    shellCwd: String,
    shellLines: List<ShellLine>,
    onRunCommand: (String) -> Unit,
    // Notes
    notes: List<VirtualNote>,
    onUpsertNote: (Long, String, String) -> Unit,
    onDeleteNote: (Long) -> Unit,
    // Browser
    bookmarks: List<VirtualBookmark>,
    browserDownloads: List<BrowserDownload>,
    onAddBookmark: (String, String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onDownloadFile: (url: String, contentDisposition: String?, mimeType: String?) -> Unit,
    onInstallDownload: (BrowserDownload) -> Unit,
    onDeleteDownload: (BrowserDownload) -> Unit,
    // Tasks & Habits
    tasks: List<VirtualTask>,
    onAddTask: (String) -> Unit,
    onToggleTask: (VirtualTask) -> Unit,
    onDeleteTask: (Long) -> Unit,
    habits: List<VirtualHabit>,
    onAddHabit: (String, Int) -> Unit,
    onIncrementHabit: (VirtualHabit, Int) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    // Store & settings
    onInstallCatalogApp: (CatalogApp) -> Unit,
    onUninstallApp: (String) -> Unit,
    onDeleteInspectedApk: (InspectedApk) -> Unit,
    onLaunchApp: (String) -> Unit,
    onUpdateInstance: (VirtualInstance) -> Unit,
    onWipeInstance: () -> Unit,
    onCloseApp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE0A1019))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xCC121B28))
                .border(0.5.dp, Color.White.copy(alpha = 0.08f))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onCloseApp) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back to virtual home", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(app.appName, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        app.packageName,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp),
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            val badgeText = when (app.runtimeType) {
                "HTML5_SANDBOX" -> "WEBBOX"
                "APK_QUARANTINE" -> "STATIC APK"
                else -> "SANDBOX"
            }
            val badgeColor = if (app.runtimeType == "APK_QUARANTINE") AmberTertiary else EmeraldPrimary
            StatusPill(
                text = badgeText,
                color = badgeColor,
                showDot = false,
                modifier = Modifier.padding(end = 10.dp)
            )
        }

        when {
            app.packageName == "com.isodroid.files" -> VirtualFilesApp(
                fsPath = fsPath,
                entries = fsEntries,
                openedFilePath = openedFilePath,
                openedFileContent = openedFileContent,
                onLoadDir = onLoadDir,
                onOpenFile = onOpenFile,
                onCloseFile = onCloseFile,
                onSaveFile = onSaveFile,
                onCreateFolder = onCreateFolder,
                onCreateFile = onCreateFile,
                onDelete = onDeleteFs
            )
            app.packageName == "com.isodroid.shell" -> VirtualTerminalApp(
                instanceName = instance.name,
                cwd = shellCwd,
                lines = shellLines,
                onRunCommand = onRunCommand
            )
            app.packageName == "com.isodroid.notes" -> VirtualNotesApp(
                instanceName = instance.name,
                notes = notes,
                onUpsertNote = onUpsertNote,
                onDeleteNote = onDeleteNote
            )
            app.packageName == "com.isodroid.browser" -> VirtualBrowserApp(
                bookmarks = bookmarks,
                downloads = browserDownloads,
                airplaneMode = instance.airplaneMode || !instance.wifiEnabled,
                onAddBookmark = onAddBookmark,
                onDeleteBookmark = onDeleteBookmark,
                onDownloadFile = onDownloadFile,
                onInstallDownload = onInstallDownload,
                onDeleteDownload = onDeleteDownload
            )
            app.packageName == "com.isodroid.calculator" -> VirtualCalcApp()
            app.packageName == "com.isodroid.clock" -> VirtualClockApp()
            app.packageName == "com.isodroid.vault" -> VirtualVaultApp(
                instanceName = instance.name,
                pictures = vaultPictures,
                onImportPicture = onImportPicture,
                onDeletePicture = onDeletePicture
            )
            app.packageName == "com.isodroid.settings" -> VirtualSettingsApp(
                instance = instance,
                onUpdate = onUpdateInstance,
                onWipe = onWipeInstance
            )
            app.packageName == "com.isodroid.store" -> VirtualStoreApp(
                installedApps = installedApps,
                onInstall = onInstallCatalogApp,
                onUninstall = onUninstallApp,
                onLaunch = onLaunchApp
            )
            app.packageName == "io.sandbox.tasks" -> VirtualTasksApp(
                tasks = tasks,
                onAdd = onAddTask,
                onToggle = onToggleTask,
                onDelete = onDeleteTask
            )
            app.packageName == "io.sandbox.canvas" -> VirtualSketchPadApp()
            app.packageName == "io.sandbox.timer" -> VirtualChronoApp()
            app.packageName == "io.sandbox.converter" -> VirtualUnitLabApp()
            app.packageName == "io.sandbox.snake" -> VirtualSnakeGameApp()
            app.packageName == "io.sandbox.habits" -> VirtualHabitsApp(
                habits = habits,
                onAdd = onAddHabit,
                onIncrement = onIncrementHabit,
                onDelete = onDeleteHabit
            )
            app.runtimeType == "APK_QUARANTINE" -> {
                val matchedApk = inspectedApks.firstOrNull { it.id == app.quarantinedApkId || it.packageHint == app.packageName }
                VirtualApkInspectorApp(
                    apk = matchedApk,
                    onUninstall = {
                        if (matchedApk != null) onDeleteInspectedApk(matchedApk)
                        else onUninstallApp(app.packageName)
                        onCloseApp()
                    }
                )
            }
            app.runtimeType == "HTML5_SANDBOX" -> VirtualHtmlRunnerApp(
                title = app.appName,
                htmlSource = app.htmlSource.orEmpty()
            )
            else -> Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Isolated app ${app.appName} has no runnable entrypoint.", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }
    }
}
