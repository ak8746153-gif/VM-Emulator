package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.PendingPackageInstall
import com.example.data.model.formatBytes
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PackageInstallerDialog(
    pending: PendingPackageInstall,
    targetInstanceName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.InstallMobile, null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text("Package Installer", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Target: $targetInstanceName",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (pending) {
                    is PendingPackageInstall.ApkPackage -> {
                        val apk = pending.apk
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VirtualAppIcon("apk", "#FBBF24", apk.fileName, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(apk.fileName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    apk.packageHint,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoChip(formatBytes(apk.fileSizeBytes))
                            InfoChip("${apk.dexCount} DEX", color = CyanSecondary)
                            InfoChip(if (apk.hasSignature) "SIGNED" else "UNSIGNED", color = if (apk.hasSignature) EmeraldPrimary else AmberTertiary)
                        }

                        InstallerRow("Native ABIs", apk.nativeAbis)
                        InstallerRow("AndroidManifest.xml", if (apk.hasManifest) "${apk.manifestBytes} bytes" else "Not found")
                        InstallerRow("Archive Entries", "${apk.entryCount} files (${apk.assetCount} assets)")
                        InstallerRow("SHA-256", "${apk.sha256.take(20)}…")

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AmberTertiary.copy(alpha = 0.14f))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Shield, null, tint = AmberTertiary, modifier = Modifier.size(18.dp))
                                Text(
                                    "Safe Quarantine Install: adds this APK as an inspectable launcher tile inside $targetInstanceName. External .dex/.so binaries are never dynamically executed on the host OS.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    is PendingPackageInstall.HtmlBundle -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VirtualAppIcon("html5", "#F59E0B", pending.name, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pending.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    pending.packageName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoChip(formatBytes(pending.fileSizeBytes))
                            StatusPill("RUNNABLE • WEBBOX", EmeraldPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.14f))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    "This HTML5/JS package will run offline inside the isolated WebBox sandbox with host file access disabled.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    is PendingPackageInstall.StoreCatalog -> {
                        val app = pending.app
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 50.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${app.packageName} • v${app.versionName}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(app.description, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            InfoChip("${app.sizeKb} KB")
                            InfoChip(app.category, color = CyanSecondary)
                            StatusPill("LOCAL RUNTIME", EmeraldPrimary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_package_install_button")
            ) {
                Icon(Icons.Rounded.InstallMobile, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    when (pending) {
                        is PendingPackageInstall.ApkPackage -> "Quarantine & Add"
                        else -> "Install"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun InstallerRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
