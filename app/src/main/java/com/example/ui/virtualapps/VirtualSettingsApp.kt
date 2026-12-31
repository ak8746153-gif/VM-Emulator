package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCatalog
import com.example.data.model.DisplayPreset
import com.example.data.model.VirtualInstance
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError

@Composable
fun VirtualSettingsApp(
    instance: VirtualInstance,
    onUpdate: (VirtualInstance) -> Unit,
    onWipe: () -> Unit
) {
    var confirmWipe by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Device Profile", style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(6.dp))
                Text("Model: ${instance.deviceProfile}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                Text("OS: ${instance.androidVersion} (API ${instance.apiLevel})", style = MaterialTheme.typography.bodySmall, color = Color.White)
                Text(
                    "Fingerprint: ${instance.buildFingerprint}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = Color(0xFF94A3B8)
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Display Form Factor", style = MaterialTheme.typography.titleSmall, color = CyanSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DisplayPreset.entries.forEach { preset ->
                        val selected = instance.displayPreset == preset.key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) EmeraldPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (selected) EmeraldPrimary else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable { onUpdate(instance.copy(displayPreset = preset.key)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(preset.label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Wallpaper", style = MaterialTheme.typography.titleSmall, color = CyanSecondary)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppCatalog.defaultWallpapers) { (key, title) ->
                        val selected = instance.wallpaperKey == key
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) EmeraldPrimary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (selected) EmeraldPrimary else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable { onUpdate(instance.copy(wallpaperKey = key)) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Virtual Hardware", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Brightness: ${(instance.virtualBrightness * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Slider(
                    value = instance.virtualBrightness,
                    onValueChange = { onUpdate(instance.copy(virtualBrightness = it)) },
                    valueRange = 0.35f..1.0f
                )
                Text("RAM Limit: ${instance.ramLimitMb} MB", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Slider(
                    value = instance.ramLimitMb.toFloat(),
                    onValueChange = { onUpdate(instance.copy(ramLimitMb = it.toInt())) },
                    valueRange = 1024f..8192f,
                    steps = 6
                )
                Text("CPU Cores: ${instance.cpuCores}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Slider(
                    value = instance.cpuCores.toFloat(),
                    onValueChange = { onUpdate(instance.copy(cpuCores = it.toInt())) },
                    valueRange = 1f..8f,
                    steps = 6
                )
                Text("Display Density: ${instance.screenDpi} DPI", style = MaterialTheme.typography.labelMedium, color = Color.White)
                Slider(
                    value = instance.screenDpi.toFloat(),
                    onValueChange = { onUpdate(instance.copy(screenDpi = it.toInt())) },
                    valueRange = 280f..560f,
                    steps = 6
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                ToggleRow("Lock Screen on Boot", instance.lockScreenEnabled) {
                    onUpdate(instance.copy(lockScreenEnabled = it))
                }
                ToggleRow("Virtual Wi-Fi", instance.wifiEnabled) {
                    onUpdate(instance.copy(wifiEnabled = it, airplaneMode = if (it) false else instance.airplaneMode))
                }
                ToggleRow("Airplane Mode", instance.airplaneMode) {
                    onUpdate(instance.copy(airplaneMode = it))
                }
                ToggleRow("Dimmed Dark Wallpaper", instance.guestDarkTheme) {
                    onUpdate(instance.copy(guestDarkTheme = it))
                }
                ToggleRow("Isolate Clipboard", instance.isolateClipboard) {
                    onUpdate(instance.copy(isolateClipboard = it))
                }
            }
        }

        item {
            Button(
                onClick = { confirmWipe = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoseError.copy(alpha = 0.24f), contentColor = RoseError)
            ) {
                Text("Factory Reset Container")
            }
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Wipe ${instance.name}?") },
            text = { Text("All virtual files, notes, vault images, tasks, inspected APKs, and extra apps inside this container will be wiped.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmWipe = false
                        onWipe()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError)
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
