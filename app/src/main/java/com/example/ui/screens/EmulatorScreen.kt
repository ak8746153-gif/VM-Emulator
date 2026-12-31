package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DisplayPreset
import com.example.data.model.InstalledApp
import com.example.data.model.LogEntry
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.VirtualInstance
import com.example.data.model.VirtualNotification
import com.example.data.model.formatBytes
import com.example.data.model.formatClockTime
import com.example.data.model.formatDateLine
import com.example.data.model.formatShortTime
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryMeter
import com.example.ui.components.VirtualAppIcon
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay

@Composable
fun EmulatorScreen(
    instance: VirtualInstance?,
    installedApps: List<InstalledApp>,
    notifications: List<VirtualNotification>,
    telemetry: TelemetrySnapshot,
    logs: List<LogEntry>,
    isWide: Boolean,
    isBooting: Boolean,
    isLocked: Boolean,
    bootStepText: String,
    bootProgress: Float,
    openAppPackage: String?,
    recentsPackages: List<String>,
    showRecents: Boolean,
    showAppDrawer: Boolean,
    showShade: Boolean,
    onBoot: () -> Unit,
    onUnlock: () -> Unit,
    onLock: () -> Unit,
    onSaveSnapshot: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onToggleRecents: () -> Unit,
    onCloseRecent: (String) -> Unit,
    onClearRecents: () -> Unit,
    onSetAppDrawer: (Boolean) -> Unit,
    onSetShade: (Boolean) -> Unit,
    onDismissNotification: (Long) -> Unit,
    onClearNotifications: () -> Unit,
    onUpdateInstance: (VirtualInstance) -> Unit,
    virtualAppContent: @Composable (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = showShade || showAppDrawer || showRecents || openAppPackage != null) {
        onBack()
    }

    var clock by remember { mutableStateOf(formatClockTime()) }
    var dateLine by remember { mutableStateOf(formatDateLine()) }
    LaunchedEffect(Unit) {
        while (true) {
            clock = formatClockTime()
            dateLine = formatDateLine()
            delay(15_000L)
        }
    }

    if (instance == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No container selected. Create one in Instances.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val currentOpenApp = remember(openAppPackage, installedApps) {
        installedApps.firstOrNull { it.packageName == openAppPackage }
    }
    val preset = DisplayPreset.fromKey(instance.displayPreset)

    val deviceBezel: @Composable (Modifier) -> Unit = { bezelModifier ->
        Box(
            modifier = bezelModifier
                .clip(RoundedCornerShape(if (preset == DisplayPreset.TABLET) 24.dp else 32.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            EmeraldPrimary.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    ),
                    shape = RoundedCornerShape(if (preset == DisplayPreset.TABLET) 24.dp else 32.dp)
                )
                .background(Color(0xFF060A10))
        ) {
            VirtualWallpaper(key = instance.wallpaperKey, darkOverlay = instance.guestDarkTheme)

            Column(modifier = Modifier.fillMaxSize()) {
                // Virtual OS Status Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(Color.Black.copy(alpha = 0.30f))
                        .clickable { if (!isLocked && !isBooting) onSetShade(!showShade) }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(clock, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                        Icon(Icons.Rounded.Shield, contentDescription = "Isolated container", tint = EmeraldPrimary, modifier = Modifier.size(12.dp))
                        if (notifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CyanSecondary)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(
                            imageVector = if (instance.airplaneMode) Icons.Rounded.AirplanemodeActive
                            else if (instance.wifiEnabled) Icons.Rounded.SignalWifi4Bar
                            else Icons.Rounded.SignalWifiOff,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp)
                        )
                        Icon(Icons.Rounded.BatteryChargingFull, null, tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                        Text("100%", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.9f))
                    }
                }

                // Virtual Display Area
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        isBooting -> BootOverlay(instance = instance, step = bootStepText, progress = bootProgress)
                        isLocked -> VirtualLockScreen(
                            instance = instance,
                            clock = clock,
                            dateLine = dateLine,
                            notifications = notifications,
                            onUnlock = onUnlock
                        )
                        showRecents -> RecentsOverlay(
                            recentsPackages = recentsPackages,
                            installedApps = installedApps,
                            onSelectApp = onLaunchApp,
                            onCloseApp = onCloseRecent,
                            onClearAll = onClearRecents
                        )
                        currentOpenApp != null -> virtualAppContent(currentOpenApp)
                        else -> VirtualLauncherHome(
                            instance = instance,
                            clock = clock,
                            dateLine = dateLine,
                            columns = if (preset == DisplayPreset.PHONE) 4 else 5,
                            installedApps = installedApps,
                            unreadNotifCount = notifications.size,
                            onOpenShade = { onSetShade(true) },
                            onLaunchApp = onLaunchApp,
                            onOpenDrawer = { onSetAppDrawer(true) }
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showAppDrawer && !isBooting && !isLocked,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut()
                    ) {
                        VirtualAppDrawer(
                            columns = if (preset == DisplayPreset.PHONE) 4 else 5,
                            installedApps = installedApps,
                            onLaunchApp = onLaunchApp,
                            onClose = { onSetAppDrawer(false) }
                        )
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showShade && !isBooting && !isLocked,
                        enter = slideInVertically { -it / 2 } + fadeIn(),
                        exit = slideOutVertically { -it / 2 } + fadeOut()
                    ) {
                        VirtualQuickShade(
                            instance = instance,
                            notifications = notifications,
                            onUpdate = onUpdateInstance,
                            onLock = onLock,
                            onDismissNotification = onDismissNotification,
                            onClearNotifications = onClearNotifications,
                            onDismiss = { onSetShade(false) }
                        )
                    }
                }

                // Virtual Android 3-Button Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Color.Black.copy(alpha = 0.44f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("virtual_nav_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onHome, modifier = Modifier.testTag("virtual_nav_home")) {
                        Icon(Icons.Rounded.Circle, stringResource(R.string.cd_home), tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onToggleRecents, modifier = Modifier.testTag("virtual_nav_recents")) {
                        Icon(Icons.Rounded.CropSquare, stringResource(R.string.cd_recents), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Realistic virtual brightness overlay
            val dimAlpha = (1f - instance.virtualBrightness.coerceIn(0.35f, 1f)) * 0.7f
            if (dimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = dimAlpha))
                )
            }
        }
    }

    if (isWide) {
        // Tablet & Foldable Dual-Pane Studio Layout
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                deviceBezel(
                    Modifier
                        .widthIn(max = preset.maxWidthDp.dp)
                        .fillMaxSize()
                )
            }
            TabletInspectorPane(
                instance = instance,
                telemetry = telemetry,
                installedCount = installedApps.size,
                notifCount = notifications.size,
                logs = logs,
                onBoot = onBoot,
                onLock = onLock,
                onSnapshot = { onSaveSnapshot("Quick $clock") },
                onUpdateInstance = onUpdateInstance,
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight()
            )
        }
    } else {
        // Compact Phone Layout
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .padding(bottom = 86.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = 6.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isBooting) Color(0xFFFBBF24) else EmeraldPrimary)
                        )
                        Column {
                            Text(instance.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${instance.androidVersion} • ${preset.label} • JAILED",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onLock) {
                            Icon(Icons.Rounded.Lock, "Lock virtual device", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onSaveSnapshot("Quick $clock") }, modifier = Modifier.testTag("emu_snapshot_button")) {
                            Icon(Icons.Rounded.BookmarkAdd, stringResource(R.string.cd_snapshot), tint = CyanSecondary, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = onBoot, modifier = Modifier.testTag("emu_reboot_button")) {
                            Icon(Icons.Rounded.PowerSettingsNew, stringResource(R.string.cd_power), tint = EmeraldPrimary, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            deviceBezel(Modifier.weight(1f).fillMaxWidth())
        }
    }
}

@Composable
private fun TabletInspectorPane(
    instance: VirtualInstance,
    telemetry: TelemetrySnapshot,
    installedCount: Int,
    notifCount: Int,
    logs: List<LogEntry>,
    onBoot: () -> Unit,
    onLock: () -> Unit,
    onSnapshot: () -> Unit,
    onUpdateInstance: (VirtualInstance) -> Unit,
    modifier: Modifier = Modifier
) {
    val memProgress = if (telemetry.hostMaxMemMb > 0L) telemetry.hostUsedMemMb.toFloat() / telemetry.hostMaxMemMb.toFloat() else 0f
    val fsCap = 256L * 1024L * 1024L
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(instance.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    StatusPill("LIVE", EmeraldPrimary)
                }
                Spacer(Modifier.height(4.dp))
                Text("${instance.androidVersion} • ${instance.deviceProfile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Text("Display Form Factor", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    DisplayPreset.entries.forEach { p ->
                        val selected = instance.displayPreset == p.key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(10.dp))
                                .clickable { onUpdateInstance(instance.copy(displayPreset = p.key)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p.label, style = MaterialTheme.typography.labelSmall, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Hardware Controls", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = onBoot, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.PowerSettingsNew, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reboot", maxLines = 1)
                    }
                    FilledTonalButton(onClick = onLock, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Lock", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onSnapshot, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Quick Snapshot")
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Container Telemetry", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                TelemetryMeter("JVM Heap", "${telemetry.hostUsedMemMb}/${telemetry.hostMaxMemMb} MB", memProgress, EmeraldPrimary)
                Spacer(Modifier.height(10.dp))
                TelemetryMeter("Jailed Storage", formatBytes(telemetry.activeInstanceFsBytes), (telemetry.activeInstanceFsBytes.toFloat() / fsCap).coerceAtLeast(0.02f), CyanSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Installed Apps: $installedCount", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Alerts: $notifCount", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Text("Recent Logcat", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    logs.take(6).forEach { entry ->
                        Text(
                            text = "${formatShortTime(entry.timestamp)} [${entry.level}] ${entry.tag}: ${entry.message}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualLockScreen(
    instance: VirtualInstance,
    clock: String,
    dateLine: String,
    notifications: List<VirtualNotification>,
    onUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .clickable(onClick = onUnlock)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 24.dp)) {
            Icon(Icons.Rounded.Lock, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(10.dp))
            Text(
                text = clock,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 60.sp
                ),
                color = Color.White
            )
            Text(
                text = "$dateLine • ${instance.deviceProfile}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            notifications.take(3).forEach { notif ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp, shape = RoundedCornerShape(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(notif.accentHex))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(notif.title, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                            Text(notif.body, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        Surface(
            onClick = onUnlock,
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            modifier = Modifier.testTag("virtual_unlock_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.LockOpen, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                Text("Tap to unlock", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun VirtualWallpaper(key: String, darkOverlay: Boolean) {
    when (key) {
        "emerald" -> DrawableAsyncImage(R.drawable.img_vm_wallpaper_emerald, stringResource(R.string.cd_wallpaper), Modifier.fillMaxSize())
        "cobalt" -> DrawableAsyncImage(R.drawable.img_vm_wallpaper_cobalt, stringResource(R.string.cd_wallpaper), Modifier.fillMaxSize())
        "matrix" -> Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF04140D), Color(0xFF072318), Color(0xFF040A08)))))
        else -> Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF0B1026), Color(0xFF132A46), Color(0xFF07121E)))))
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (darkOverlay) 0.24f else 0.05f)))
}

@Composable
private fun VirtualLauncherHome(
    instance: VirtualInstance,
    clock: String,
    dateLine: String,
    columns: Int,
    installedApps: List<InstalledApp>,
    unreadNotifCount: Int,
    onOpenShade: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val dockPackages = listOf("com.isodroid.files", "com.isodroid.shell", "com.isodroid.browser", "com.isodroid.store")
    val dockApps = remember(installedApps) { dockPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } } }
    val gridApps = remember(installedApps) { installedApps.filter { it.packageName !in dockPackages }.take(columns * 3) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                contentPadding = 16.dp,
                onClick = onOpenShade
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(clock, style = MaterialTheme.typography.displayLarge.copy(fontFamily = SpaceGroteskFontFamily, fontSize = 38.sp), color = Color.White)
                        Text("$dateLine • ${instance.androidVersion}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.74f))
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(text = "ISOLATED", color = EmeraldPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Notifications, null, tint = CyanSecondary, modifier = Modifier.size(13.dp))
                            Text("$unreadNotifCount alerts", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth().height(256.dp)
            ) {
                items(gridApps, key = { it.packageName }) { app ->
                    LauncherAppTile(app = app, onClick = { onLaunchApp(app.packageName) })
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                onClick = onOpenDrawer,
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.testTag("open_app_drawer_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Apps, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("All Apps (${installedApps.size})", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0x99121B28))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.forEach { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("dock_app_${app.iconKey}")
                    ) {
                        VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 44.dp, cornerRadius = 15.dp)
                        Spacer(Modifier.height(3.dp))
                        Text(app.appName, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.9f), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun LauncherAppTile(app: InstalledApp, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("launcher_app_${app.packageName}")
    ) {
        VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 46.dp, cornerRadius = 16.dp)
        Spacer(Modifier.height(5.dp))
        Text(
            text = app.appName,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun VirtualAppDrawer(
    columns: Int,
    installedApps: List<InstalledApp>,
    onLaunchApp: (String) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        if (query.isBlank()) installedApps
        else installedApps.filter { it.appName.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xE80B111B)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("App Drawer", style = MaterialTheme.typography.titleLarge, color = Color.White)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close drawer", tint = Color.White) }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search container apps...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                LauncherAppTile(app = app, onClick = { onLaunchApp(app.packageName) })
            }
        }
    }
}

@Composable
private fun VirtualQuickShade(
    instance: VirtualInstance,
    notifications: List<VirtualNotification>,
    onUpdate: (VirtualInstance) -> Unit,
    onLock: () -> Unit,
    onDismissNotification: (Long) -> Unit,
    onClearNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xE0070B12)).clickable(onClick = onDismiss).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Quick Settings • ${instance.name}", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    IconButton(onClick = onLock) { Icon(Icons.Rounded.Lock, "Lock", tint = CyanSecondary, modifier = Modifier.size(18.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickTile("Wi-Fi", instance.wifiEnabled && !instance.airplaneMode, Icons.Rounded.SignalWifi4Bar, Modifier.weight(1f)) {
                        onUpdate(instance.copy(wifiEnabled = !instance.wifiEnabled, airplaneMode = false))
                    }
                    QuickTile("Airplane", instance.airplaneMode, Icons.Rounded.AirplanemodeActive, Modifier.weight(1f)) {
                        onUpdate(instance.copy(airplaneMode = !instance.airplaneMode))
                    }
                    QuickTile("Dim", instance.guestDarkTheme, Icons.Rounded.DarkMode, Modifier.weight(1f)) {
                        onUpdate(instance.copy(guestDarkTheme = !instance.guestDarkTheme))
                    }
                    QuickTile("Clip Jail", instance.isolateClipboard, Icons.Rounded.Lock, Modifier.weight(1f)) {
                        onUpdate(instance.copy(isolateClipboard = !instance.isolateClipboard))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.BrightnessMedium, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                    Slider(
                        value = instance.virtualBrightness,
                        onValueChange = { onUpdate(instance.copy(virtualBrightness = it)) },
                        valueRange = 0.35f..1.0f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notifications (${notifications.size})", style = MaterialTheme.typography.labelLarge, color = Color.White)
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = onClearNotifications) { Text("Clear all", color = CyanSecondary) }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Text("No active notifications in this container.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
            }
        } else {
            items(notifications, key = { it.id }) { notif ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(parseHexColor(notif.accentHex)))
                                Text(notif.sourceApp, style = MaterialTheme.typography.labelSmall, color = parseHexColor(notif.accentHex))
                                Text("• ${formatShortTime(notif.timestamp)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(notif.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(notif.body, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                        }
                        IconButton(onClick = { onDismissNotification(notif.id) }) {
                            Icon(Icons.Rounded.Close, "Dismiss", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (active) EmeraldPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f)
    val tint = if (active) EmeraldPrimary else Color.White.copy(alpha = 0.7f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}

@Composable
private fun RecentsOverlay(
    recentsPackages: List<String>,
    installedApps: List<InstalledApp>,
    onSelectApp: (String) -> Unit,
    onCloseApp: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val apps = remember(recentsPackages, installedApps) {
        recentsPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    }
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xD9070B12)).padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Recent Container Apps", style = MaterialTheme.typography.titleLarge, color = Color.White)
        Spacer(Modifier.height(16.dp))
        if (apps.isEmpty()) {
            Text("No active tasks in this container.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    GlassCard(modifier = Modifier.width(164.dp), elevated = true, onClick = { onSelectApp(app.packageName) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(app.appName, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onCloseApp(app.packageName) }) {
                                Icon(Icons.Rounded.Close, "Close ${app.appName}", tint = RoseError, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 56.dp)
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(app.packageName, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 9.sp), color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            TextButton(onClick = onClearAll) { Text("Clear All Tasks", color = RoseError) }
        }
    }
}

@Composable
private fun BootOverlay(instance: VirtualInstance, step: String, progress: Float) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xF5060A10)).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DrawableAsyncImage(R.drawable.img_sandbox_shield, stringResource(R.string.cd_sandbox_shield), Modifier.size(110.dp).clip(RoundedCornerShape(28.dp)))
        Spacer(Modifier.height(18.dp))
        Text("IsoDroid", style = MaterialTheme.typography.headlineLarge, color = EmeraldPrimary)
        Text("${instance.androidVersion} • ${instance.deviceProfile}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
        Spacer(Modifier.height(22.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(0.76f).height(6.dp).clip(RoundedCornerShape(50)),
            color = EmeraldPrimary,
            trackColor = EmeraldPrimary.copy(alpha = 0.2f),
            strokeCap = StrokeCap.Round
        )
        Spacer(Modifier.height(10.dp))
        Text(step, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = CyanSecondary, textAlign = TextAlign.Center)
    }
}
