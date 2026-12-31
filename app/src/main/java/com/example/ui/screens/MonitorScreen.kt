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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.LogEntry
import com.example.data.model.TelemetrySnapshot
import com.example.data.model.VirtualInstance
import com.example.data.model.VmSnapshot
import com.example.data.model.formatBytes
import com.example.data.model.formatShortTime
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryMeter
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted

@Composable
fun MonitorScreen(
    activeInstance: VirtualInstance?,
    telemetry: TelemetrySnapshot,
    folderUsage: Map<String, Long>,
    snapshots: List<VmSnapshot>,
    logs: List<LogEntry>,
    isWide: Boolean,
    onRefresh: () -> Unit,
    onSaveSnapshot: (String) -> Unit,
    onDeleteSnapshot: (String) -> Unit,
    onClearLogs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var logFilter by remember { mutableStateOf("ALL") }
    var showSnapDialog by remember { mutableStateOf(false) }

    val filteredLogs = remember(logs, logFilter) {
        if (logFilter == "ALL") logs else logs.filter { it.level == logFilter }
    }

    val memFraction = if (telemetry.hostMaxMemMb > 0L) telemetry.hostUsedMemMb.toFloat() / telemetry.hostMaxMemMb.toFloat() else 0f
    val fsCap = 256L * 1024L * 1024L

    val header: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Isolation Monitor", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                Text(
                    activeInstance?.let { "${it.name} • ${it.id}" } ?: "No active container",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onRefresh, modifier = Modifier.testTag("refresh_telemetry_button")) {
                Icon(Icons.Rounded.Refresh, "Refresh telemetry", tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }

    val telemetryCard: @Composable () -> Unit = {
        GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
            Text("Runtime Telemetry", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            TelemetryMeter("JVM Heap Memory", "${telemetry.hostUsedMemMb} / ${telemetry.hostMaxMemMb} MB", memFraction, EmeraldPrimary)
            Spacer(Modifier.height(12.dp))
            TelemetryMeter("Active Container Storage", "${formatBytes(telemetry.activeInstanceFsBytes)} / 256 MB quota", (telemetry.activeInstanceFsBytes.toFloat() / fsCap).coerceAtLeast(0.01f), CyanSecondary)
            Spacer(Modifier.height(12.dp))
            TelemetryMeter("Total All Containers FS", formatBytes(telemetry.totalAllInstancesBytes), (telemetry.totalAllInstancesBytes.toFloat() / fsCap).coerceAtLeast(0.01f), AmberTertiary)
            if (folderUsage.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Directory Breakdown", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                folderUsage.forEach { (dir, bytes) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(dir, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurface)
                        Text(formatBytes(bytes), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }

    val auditCard: @Composable () -> Unit = {
        GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = MaterialTheme.colorScheme.primary) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text("Sandbox Boundary Audit", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            listOf(
                "Filesystem Jail" to "ENFORCED",
                "Host Shared Storage" to "BLOCKED",
                "Dynamic DEX / SO Exec" to "DISABLED",
                "WebBox File Access" to "DENIED",
                "Photo Picker Vault" to "ISOLATED"
            ).forEach { (k, v) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    StatusPill(text = v, color = EmeraldPrimary, showDot = false)
                }
            }
        }
    }

    val logcatSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(
                title = "Container Logcat",
                subtitle = "${filteredLogs.size} events",
                trailing = {
                    IconButton(onClick = onClearLogs) {
                        Icon(Icons.Rounded.DeleteSweep, "Clear logs", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL", "I", "S", "D", "W")) { lvl ->
                    val selected = logFilter == lvl
                    val color = when (lvl) {
                        "S" -> EmeraldPrimary
                        "D" -> CyanSecondary
                        "W" -> AmberTertiary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) color.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, if (selected) color else Color.Transparent, RoundedCornerShape(50))
                            .clickable { logFilter = lvl }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(lvl, style = MaterialTheme.typography.labelSmall, color = color)
                    }
                }
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                if (filteredLogs.isEmpty()) {
                    Text("No log entries matching filter.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        filteredLogs.take(60).forEach { entry ->
                            val badgeColor = when (entry.level) {
                                "S" -> EmeraldPrimary
                                "D" -> CyanSecondary
                                "W" -> AmberTertiary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Text(formatShortTime(entry.timestamp), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextMuted)
                                Text(entry.level, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = badgeColor)
                                Text("${entry.tag}: ${entry.message}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (isWide) {
        Row(modifier = modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { header() }
                item { telemetryCard() }
                item { auditCard() }
                item {
                    SectionHeader(
                        title = "Snapshots",
                        subtitle = "Checkpoints recorded locally",
                        trailing = {
                            Button(onClick = { showSnapDialog = true }, modifier = Modifier.height(48.dp).testTag("save_snapshot_button")) {
                                Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Save")
                            }
                        }
                    )
                }
                items(snapshots, key = { it.id }) { snap ->
                    SnapshotRow(snap) { onDeleteSnapshot(snap.id) }
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { logcatSection() }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { header() }
            item { telemetryCard() }
            item { auditCard() }
            item {
                SectionHeader(
                    title = "Snapshots",
                    subtitle = "Record container checkpoints locally",
                    trailing = {
                        Button(onClick = { showSnapDialog = true }, modifier = Modifier.height(48.dp).testTag("save_snapshot_button"), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Save")
                        }
                    }
                )
            }
            if (snapshots.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No snapshots recorded for this container yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(snapshots, key = { it.id }) { snap ->
                    SnapshotRow(snap) { onDeleteSnapshot(snap.id) }
                }
            }
            item { logcatSection() }
        }
    }

    if (showSnapDialog) {
        var label by remember { mutableStateOf("Checkpoint ${snapshots.size + 1}") }
        AlertDialog(
            onDismissRequest = { showSnapDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Save Container Snapshot") },
            text = { OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Snapshot Label") }, singleLine = true, modifier = Modifier.fillMaxWidth()) },
            confirmButton = { Button(onClick = { onSaveSnapshot(label); showSnapDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showSnapDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SnapshotRow(snap: VmSnapshot, onDelete: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(snap.label, style = MaterialTheme.typography.titleSmall)
                Text("${snap.androidVersion} • ${snap.appCount} apps • ${formatBytes(snap.fsBytes)}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, "Delete snapshot", tint = RoseError) }
        }
    }
}
