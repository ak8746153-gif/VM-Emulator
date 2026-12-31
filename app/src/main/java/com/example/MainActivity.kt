package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.StudioTab
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.PackageInstallerDialog
import com.example.ui.screens.EmulatorScreen
import com.example.ui.screens.InstancesScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.PackagesScreen
import com.example.ui.theme.IsoDroidTheme
import com.example.ui.theme.LocalIsLightGlass
import com.example.ui.virtualapps.VirtualAppHost
import com.example.ui.vm.IsoDroidViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as IsoDroidApp
        setContent {
            val vm: IsoDroidViewModel = viewModel(factory = IsoDroidViewModel.Factory(app.container.repository))
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()

            IsoDroidTheme(themeMode = themeMode) {
                IsoDroidStudioRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun IsoDroidStudioRoot(vm: IsoDroidViewModel) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val instances by vm.instances.collectAsStateWithLifecycle()
    val activeInstance by vm.activeInstance.collectAsStateWithLifecycle()
    val installedApps by vm.installedApps.collectAsStateWithLifecycle()
    val inspectedApks by vm.inspectedApks.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val browserDownloads by vm.browserDownloads.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val habits by vm.habits.collectAsStateWithLifecycle()
    val snapshots by vm.snapshots.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val telemetry by vm.telemetry.collectAsStateWithLifecycle()
    val folderUsage by vm.folderUsage.collectAsStateWithLifecycle()
    val vaultPictures by vm.vaultPictures.collectAsStateWithLifecycle()
    val pendingInstall by vm.pendingInstall.collectAsStateWithLifecycle()

    val isBooting by vm.isBooting.collectAsStateWithLifecycle()
    val isLocked by vm.isLocked.collectAsStateWithLifecycle()
    val bootStepText by vm.bootStepText.collectAsStateWithLifecycle()
    val bootProgress by vm.bootProgress.collectAsStateWithLifecycle()
    val openAppPackage by vm.openAppPackage.collectAsStateWithLifecycle()
    val recentsPackages by vm.recentsPackages.collectAsStateWithLifecycle()
    val showRecents by vm.showRecents.collectAsStateWithLifecycle()
    val showAppDrawer by vm.showAppDrawer.collectAsStateWithLifecycle()
    val showShade by vm.showShade.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    val fsPath by vm.fsPath.collectAsStateWithLifecycle()
    val fsEntries by vm.fsEntries.collectAsStateWithLifecycle()
    val openedFilePath by vm.openedFilePath.collectAsStateWithLifecycle()
    val openedFileContent by vm.openedFileContent.collectAsStateWithLifecycle()
    val shellCwd by vm.shellCwd.collectAsStateWithLifecycle()
    val shellLines by vm.shellLines.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    BackHandler(enabled = selectedTab != StudioTab.INSTANCES && openAppPackage == null && !showAppDrawer && !showRecents && !showShade) {
        vm.selectTab(StudioTab.INSTANCES)
    }

    AmbientGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (isWide) 18.dp else 92.dp)
                    )
                }
            ) { _ ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    if (isWide) {
                        FloatingGlassNavRail(
                            selectedTab = selectedTab,
                            onSelectTab = vm::selectTab,
                            modifier = Modifier
                                .padding(start = 10.dp, top = 12.dp, bottom = 12.dp)
                                .fillMaxHeight()
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (selectedTab) {
                            StudioTab.INSTANCES -> InstancesScreen(
                                instances = instances,
                                activeInstanceId = activeInstance?.id,
                                telemetry = telemetry,
                                themeMode = themeMode,
                                isWide = isWide,
                                onCycleThemeMode = vm::cycleThemeMode,
                                onBootInstance = { vm.bootActiveInstance(it) },
                                onStopInstance = { vm.stopActiveInstance(it) },
                                onSelectInstance = { vm.selectInstance(it, openEmulator = false) },
                                onCloneInstance = vm::cloneInstance,
                                onDeleteInstance = vm::deleteInstance,
                                onCreateInstance = vm::createInstance
                            )

                            StudioTab.EMULATOR -> EmulatorScreen(
                                instance = activeInstance,
                                installedApps = installedApps,
                                notifications = notifications,
                                telemetry = telemetry,
                                logs = logs,
                                isWide = isWide,
                                isBooting = isBooting,
                                isLocked = isLocked,
                                bootStepText = bootStepText,
                                bootProgress = bootProgress,
                                openAppPackage = openAppPackage,
                                recentsPackages = recentsPackages,
                                showRecents = showRecents,
                                showAppDrawer = showAppDrawer,
                                showShade = showShade,
                                onBoot = { vm.bootActiveInstance() },
                                onUnlock = vm::unlockVirtualDevice,
                                onLock = vm::lockVirtualDevice,
                                onSaveSnapshot = vm::saveSnapshot,
                                onLaunchApp = vm::launchVirtualApp,
                                onBack = vm::pressVirtualBack,
                                onHome = vm::pressVirtualHome,
                                onToggleRecents = vm::toggleRecents,
                                onCloseRecent = vm::closeRecentApp,
                                onClearRecents = vm::clearAllRecents,
                                onSetAppDrawer = vm::setShowAppDrawer,
                                onSetShade = vm::setShowShade,
                                onDismissNotification = vm::dismissNotification,
                                onClearNotifications = vm::clearNotifications,
                                onUpdateInstance = vm::updateInstance,
                                virtualAppContent = { app ->
                                    activeInstance?.let { inst ->
                                        VirtualAppHost(
                                            app = app,
                                            instance = inst,
                                            installedApps = installedApps,
                                            inspectedApks = inspectedApks,
                                            fsPath = fsPath,
                                            fsEntries = fsEntries,
                                            openedFilePath = openedFilePath,
                                            openedFileContent = openedFileContent,
                                            onLoadDir = vm::loadDirectory,
                                            onOpenFile = vm::openFile,
                                            onCloseFile = vm::closeOpenedFile,
                                            onSaveFile = vm::saveOpenedFile,
                                            onCreateFolder = vm::createFolder,
                                            onCreateFile = vm::createFile,
                                            onDeleteFs = vm::deleteFsEntry,
                                            vaultPictures = vaultPictures,
                                            onImportPicture = vm::importPictureToVault,
                                            onDeletePicture = vm::deleteVaultPicture,
                                            shellCwd = shellCwd,
                                            shellLines = shellLines,
                                            onRunCommand = vm::runShellCommand,
                                            notes = notes,
                                            onUpsertNote = vm::upsertNote,
                                            onDeleteNote = vm::deleteNote,
                                            bookmarks = bookmarks,
                                            browserDownloads = browserDownloads,
                                            onAddBookmark = vm::addBookmark,
                                            onDeleteBookmark = vm::deleteBookmark,
                                            onDownloadFile = vm::startBrowserDownload,
                                            onInstallDownload = vm::openDownloadedFileForInstaller,
                                            onDeleteDownload = vm::deleteBrowserDownload,
                                            tasks = tasks,
                                            onAddTask = vm::addTask,
                                            onToggleTask = vm::toggleTask,
                                            onDeleteTask = vm::deleteTask,
                                            habits = habits,
                                            onAddHabit = vm::addHabit,
                                            onIncrementHabit = vm::incrementHabit,
                                            onDeleteHabit = vm::deleteHabit,
                                            onInstallCatalogApp = vm::installCatalogAppDirect,
                                            onUninstallApp = vm::uninstallApp,
                                            onDeleteInspectedApk = vm::deleteInspectedApk,
                                            onLaunchApp = vm::launchVirtualApp,
                                            onUpdateInstance = vm::updateInstance,
                                            onWipeInstance = vm::wipeActiveInstance,
                                            onCloseApp = vm::pressVirtualHome
                                        )
                                    }
                                }
                            )

                            StudioTab.PACKAGES -> PackagesScreen(
                                activeInstance = activeInstance,
                                installedApps = installedApps,
                                inspectedApks = inspectedApks,
                                isWide = isWide,
                                onPromptInstallCatalogApp = vm::promptInstallCatalogApp,
                                onInstallCustomHtmlApp = vm::installCustomHtmlApp,
                                onUninstallApp = vm::uninstallApp,
                                onLaunchApp = { pkg ->
                                    vm.selectTab(StudioTab.EMULATOR)
                                    vm.launchVirtualApp(pkg)
                                },
                                onOpenDocumentForInstaller = vm::openDocumentForInstaller,
                                onDeleteInspectedApk = vm::deleteInspectedApk
                            )

                            StudioTab.MONITOR -> MonitorScreen(
                                activeInstance = activeInstance,
                                telemetry = telemetry,
                                folderUsage = folderUsage,
                                snapshots = snapshots,
                                logs = logs,
                                isWide = isWide,
                                onRefresh = vm::refreshTelemetry,
                                onSaveSnapshot = vm::saveSnapshot,
                                onDeleteSnapshot = vm::deleteSnapshot,
                                onClearLogs = vm::clearLogs
                            )
                        }

                        if (!isWide) {
                            FloatingGlassNavBar(
                                selectedTab = selectedTab,
                                onSelectTab = vm::selectTab,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .widthIn(max = 520.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        pendingInstall?.let { pending ->
            PackageInstallerDialog(
                pending = pending,
                targetInstanceName = activeInstance?.name ?: "Sandbox",
                onConfirm = vm::confirmPendingInstall,
                onDismiss = vm::dismissPendingInstall
            )
        }
    }
}

@Composable
private fun FloatingGlassNavRail(
    selectedTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = LocalIsLightGlass.current
    val fill = if (isLight) Color.White.copy(alpha = 0.78f) else Color(0xCC101824)
    val borderTop = if (isLight) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.22f)
    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = modifier
            .width(86.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, Brush.linearGradient(listOf(borderTop, Color.White.copy(alpha = 0.08f))), shape)
            .padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        StudioTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon = when (tab) {
                StudioTab.INSTANCES -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
                StudioTab.EMULATOR -> if (selected) Icons.Rounded.PhoneAndroid else Icons.Outlined.PhoneAndroid
                StudioTab.PACKAGES -> if (selected) Icons.Rounded.Inventory2 else Icons.Outlined.Inventory2
                StudioTab.MONITOR -> if (selected) Icons.Rounded.MonitorHeart else Icons.Outlined.MonitorHeart
            }
            val pillColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent
            val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(pillColor)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 10.dp)
                    .testTag("rail_tab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                Text(tab.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
            }
        }
    }
}

@Composable
private fun FloatingGlassNavBar(
    selectedTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = LocalIsLightGlass.current
    val fill = if (isLight) Color.White.copy(alpha = 0.84f) else Color(0xCC101824)
    val borderTop = if (isLight) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.22f)
    val shape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(1.dp, Brush.linearGradient(listOf(borderTop, Color.White.copy(alpha = 0.08f))), shape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon = when (tab) {
                StudioTab.INSTANCES -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
                StudioTab.EMULATOR -> if (selected) Icons.Rounded.PhoneAndroid else Icons.Outlined.PhoneAndroid
                StudioTab.PACKAGES -> if (selected) Icons.Rounded.Inventory2 else Icons.Outlined.Inventory2
                StudioTab.MONITOR -> if (selected) Icons.Rounded.MonitorHeart else Icons.Outlined.MonitorHeart
            }
            val pillColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent
            val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(pillColor)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp)
                    .testTag("nav_tab_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                Text(tab.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
            }
        }
    }
}
