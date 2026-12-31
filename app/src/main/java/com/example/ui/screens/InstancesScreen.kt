package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppCatalog
import com.example.data.model.DisplayPreset
import com.example.data.model.StudioThemeMode
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.VirtualInstance
import com.example.data.model.formatBytes
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.GlassCard
import com.example.ui.components.InfoChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted

@Composable
fun InstancesScreen(
    instances: List<VirtualInstance>,
    activeInstanceId: String?,
    telemetry: TelemetrySnapshot,
    themeMode: StudioThemeMode,
    isWide: Boolean,
    onCycleThemeMode: () -> Unit,
    onBootInstance: (VirtualInstance) -> Unit,
    onStopInstance: (VirtualInstance) -> Unit,
    onSelectInstance: (VirtualInstance) -> Unit,
    onCloneInstance: (VirtualInstance) -> Unit,
    onDeleteInstance: (VirtualInstance) -> Unit,
    onCreateInstance: (
        name: String,
        profileIndex: Int,
        deviceProfile: String,
        ramLimitMb: Int,
        cpuCores: Int,
        screenDpi: Int,
        wallpaperKey: String,
        displayPreset: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<VirtualInstance?>(null) }
    val selectedInstance = remember(instances, activeInstanceId) {
        instances.firstOrNull { it.id == activeInstanceId } ?: instances.firstOrNull()
    }

    val themeIcon = when (themeMode) {
        StudioThemeMode.DARK_GLASS -> Icons.Rounded.DarkMode
        StudioThemeMode.LIGHT_GLASS -> Icons.Rounded.LightMode
        StudioThemeMode.DYNAMIC -> Icons.Rounded.Palette
    }

    val mainList: @Composable (Modifier, Boolean) -> Unit = { listModifier, includeDetailHero ->
        LazyColumn(
            modifier = listModifier,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = if (isWide) 8.dp else 16.dp,
                top = 12.dp,
                bottom = if (isWide) 24.dp else 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("IsoDroid", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                            StatusPill(text = "JAIL ACTIVE", color = MaterialTheme.colorScheme.primary)
                        }
                        Text("Isolated virtual Android containers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onCycleThemeMode, modifier = Modifier.testTag("cycle_theme_button")) {
                        Icon(themeIcon, "Switch theme (${themeMode.label})", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (includeDetailHero) {
                item { HeroSummaryCard(instances.size, telemetry) }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.weight(1f).height(50.dp).testTag("create_instance_button"),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Container", maxLines = 1)
                    }
                    if (selectedInstance != null) {
                        FilledTonalButton(
                            onClick = { onBootInstance(selectedInstance) },
                            modifier = Modifier.weight(1f).height(50.dp).testTag("quick_boot_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open Emulator", maxLines = 1)
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Containers", subtitle = "Each instance has its own apps, vault, files & notifications")
            }

            if (instances.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DrawableAsyncImage(
                                R.drawable.img_sandbox_shield,
                                stringResource(R.string.cd_sandbox_shield),
                                Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("No containers yet", style = MaterialTheme.typography.titleMedium)
                            Text("Create an isolated Android container to begin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(instances, key = { it.id }) { instance ->
                    InstanceCard(
                        instance = instance,
                        isSelected = instance.id == activeInstanceId,
                        onClick = { onSelectInstance(instance) },
                        onBoot = { onBootInstance(instance) },
                        onStop = { onStopInstance(instance) },
                        onClone = { onCloneInstance(instance) },
                        onDelete = { deleteCandidate = instance }
                    )
                }
            }

            if (!isWide) {
                item { IsolationGuaranteeCard() }
            }
        }
    }

    if (isWide) {
        Row(modifier = modifier.fillMaxSize()) {
            mainList(Modifier.weight(1.1f).fillMaxHeight(), false)
            LazyColumn(
                modifier = Modifier.weight(0.9f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { HeroSummaryCard(instances.size, telemetry) }
                selectedInstance?.let { inst ->
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = MaterialTheme.colorScheme.primary) {
                            Text("Selected Container", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(inst.name, style = MaterialTheme.typography.headlineSmall)
                            Text("${inst.androidVersion} • API ${inst.apiLevel} • ${inst.deviceProfile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                InfoChip(inst.displayPreset, color = CyanSecondary)
                                InfoChip("${inst.ramLimitMb} MB RAM")
                                InfoChip("${inst.cpuCores} vCPU")
                                InfoChip("${inst.screenDpi} DPI")
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Fingerprint: ${inst.buildFingerprint}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(onClick = { onBootInstance(inst) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (inst.isRunning) "Resume in Emulator" else "Boot Container")
                            }
                        }
                    }
                }
                item { IsolationGuaranteeCard() }
            }
        }
    } else {
        mainList(modifier.fillMaxSize(), true)
    }

    if (showCreateDialog) {
        CreateInstanceDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, profileIdx, device, ram, cores, dpi, wall, preset ->
                showCreateDialog = false
                onCreateInstance(name, profileIdx, device, ram, cores, dpi, wall, preset)
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete ${target.name}?") },
            text = { Text("This permanently erases the container's isolated filesystem, installed apps, vault photos, notes, and snapshots.") },
            confirmButton = {
                Button(
                    onClick = { onDeleteInstance(target); deleteCandidate = null },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteCandidate = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HeroSummaryCard(count: Int, telemetry: TelemetrySnapshot) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 0.dp,
        elevated = true,
        accentBorder = MaterialTheme.colorScheme.primary
    ) {
        Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.0f)) {
            DrawableAsyncImage(R.drawable.img_hero_virtual_core, stringResource(R.string.cd_hero_banner), Modifier.fillMaxSize())
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0x33070B11), Color(0xCC070B11)))
                )
            )
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                Text("$count Virtual Machines", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoChip("FS ${formatBytes(telemetry.totalAllInstancesBytes)}", color = EmeraldPrimary)
                    InfoChip("${telemetry.cpuCoresAvailable} HOST CORES", color = CyanSecondary)
                    InfoChip("${telemetry.hostUsedMemMb}/${telemetry.hostMaxMemMb} MB", color = Color.White.copy(alpha = 0.9f))
                }
            }
        }
    }
}

@Composable
private fun IsolationGuaranteeCard() {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Host Isolation Guarantee", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                Text(stringResource(R.string.policy_isolation_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun InstanceCard(
    instance: VirtualInstance,
    isSelected: Boolean,
    onClick: () -> Unit,
    onBoot: () -> Unit,
    onStop: () -> Unit,
    onClone: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = if (instance.isRunning) EmeraldPrimary else MaterialTheme.colorScheme.secondary
    GlassCard(
        modifier = Modifier.fillMaxWidth().testTag("instance_card_${instance.id}"),
        accentBorder = if (isSelected) MaterialTheme.colorScheme.primary else null,
        elevated = isSelected,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PhoneAndroid, stringResource(R.string.cd_instance_icon), tint = accent, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(instance.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    StatusPill(if (instance.isRunning) "RUNNING" else "READY", if (instance.isRunning) EmeraldPrimary else TextMuted)
                }
                Text("${instance.androidVersion} • ${instance.displayPreset} • ${instance.deviceProfile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoChip("${instance.ramLimitMb} MB", color = MaterialTheme.colorScheme.onSurface)
            InfoChip("${instance.cpuCores} vCPU", color = MaterialTheme.colorScheme.secondary)
            InfoChip("${instance.screenDpi} DPI")
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = onBoot,
                modifier = Modifier.weight(1f).height(48.dp).testTag("boot_button_${instance.id}"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (instance.isRunning) "Resume" else "Boot VM")
            }
            if (instance.isRunning) {
                IconButton(onClick = onStop) { Icon(Icons.Rounded.Stop, "Suspend", tint = MaterialTheme.colorScheme.tertiary) }
            }
            IconButton(onClick = onClone) { Icon(Icons.Rounded.ContentCopy, "Clone", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.cd_delete), tint = RoseError) }
        }
    }
}

@Composable
private fun CreateInstanceDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String, Int, Int, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Dev Sandbox") }
    var deviceModel by remember { mutableStateOf("IsoPhone 15") }
    var profileIdx by remember { mutableIntStateOf(1) }
    var ramMb by remember { mutableFloatStateOf(4096f) }
    var cores by remember { mutableFloatStateOf(4f) }
    var dpi by remember { mutableFloatStateOf(420f) }
    var wallpaperKey by remember { mutableStateOf("emerald") }
    var presetKey by remember { mutableStateOf("PHONE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("New Virtual Container", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Container Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("new_vm_name_input"))
                OutlinedTextField(value = deviceModel, onValueChange = { deviceModel = it }, label = { Text("Device Profile") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Form Factor", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DisplayPreset.entries.forEach { p ->
                        val selected = presetKey == p.key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(10.dp))
                                .clickable { presetKey = p.key }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Text("Android OS Profile", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppCatalog.androidProfiles.size) { idx ->
                        val label = AppCatalog.androidProfiles[idx].first
                        val selected = idx == profileIdx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { profileIdx = idx }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Memory, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                        Text("RAM Cap", style = MaterialTheme.typography.labelMedium)
                    }
                    Text("${ramMb.toInt()} MB", style = MaterialTheme.typography.labelSmall)
                }
                Slider(value = ramMb, onValueChange = { ramMb = it }, valueRange = 1024f..8192f, steps = 6)

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("vCPU: ${cores.toInt()}", style = MaterialTheme.typography.labelMedium)
                        Slider(value = cores, onValueChange = { cores = it }, valueRange = 1f..8f, steps = 6)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("DPI: ${dpi.toInt()}", style = MaterialTheme.typography.labelMedium)
                        Slider(value = dpi, onValueChange = { dpi = it }, valueRange = 280f..560f, steps = 6)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppCatalog.defaultWallpapers) { (key, title) ->
                        val selected = wallpaperKey == key
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.secondary else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { wallpaperKey = key }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(if (key == "emerald") EmeraldPrimary else CyanSecondary))
                            Text(title, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, profileIdx, deviceModel, ramMb.toInt(), cores.toInt(), dpi.toInt(), wallpaperKey, presetKey) },
                modifier = Modifier.testTag("confirm_create_vm_button")
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
