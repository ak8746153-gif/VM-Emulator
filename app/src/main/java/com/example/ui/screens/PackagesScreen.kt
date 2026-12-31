package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCatalog
import com.example.data.model.CatalogApp
import com.example.data.model.InspectedApk
import com.example.data.model.InstalledApp
import com.example.data.model.STARTER_WEB_APP_HTML
import com.example.data.model.VirtualInstance
import com.example.data.model.formatBytes
import com.example.ui.components.GlassCard
import com.example.ui.components.InfoChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VirtualAppIcon
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError

@Composable
fun PackagesScreen(
    activeInstance: VirtualInstance?,
    installedApps: List<InstalledApp>,
    inspectedApks: List<InspectedApk>,
    isWide: Boolean,
    onPromptInstallCatalogApp: (CatalogApp) -> Unit,
    onInstallCustomHtmlApp: (name: String, packageName: String, html: String, accentHex: String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenDocumentForInstaller: (android.net.Uri) -> Unit,
    onDeleteInspectedApk: (InspectedApk) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var showHtmlStudio by remember { mutableStateOf(false) }

    val packagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onOpenDocumentForInstaller(uri)
    }

    val installedPkgs = remember(installedApps) { installedApps.map { it.packageName }.toSet() }

    val headerActions: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                Text("Package Installer", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("Target container: ${activeInstance?.name ?: "None"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        packagePicker.launch(
                            arrayOf(
                                "application/vnd.android.package-archive",
                                "application/zip",
                                "text/html",
                                "*/*"
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("import_apk_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.InstallMobile, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Install APK / HTML", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { showHtmlStudio = true },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("create_html_app_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Code, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New WebApp", maxLines = 1)
                }
            }
        }
    }

    val catalogCards: @Composable () -> Unit = {
        AppCatalog.storeApps.forEach { app ->
            val isInstalled = app.packageName in installedPkgs
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 50.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(app.appName, style = MaterialTheme.typography.titleMedium)
                            InfoChip(app.category, color = CyanSecondary)
                        }
                        Text(app.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${app.packageName} • v${app.versionName} • ${app.sizeKb} KB", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isInstalled) {
                        Button(onClick = { onLaunchApp(app.packageName) }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Launch in VM")
                        }
                        OutlinedButton(onClick = { onUninstallApp(app.packageName) }, modifier = Modifier.height(48.dp), shape = RoundedCornerShape(14.dp)) {
                            Text("Remove", color = RoseError)
                        }
                    } else {
                        Button(
                            onClick = { onPromptInstallCatalogApp(app) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("install_${app.packageName}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f), contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Install Package")
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    if (isWide) {
        // Tablet Dual-Pane Packages Workspace
        Row(modifier = modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1.08f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { headerActions() }
                item { SectionHeader("IsoStore Catalog", "Verified local sandbox apps") }
                item { catalogCards() }
            }
            LazyColumn(
                modifier = Modifier.weight(0.92f).fillMaxHeight(),
                contentPadding = PaddingValues(start = 8.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { SectionHeader("Quarantined APKs (${inspectedApks.size})", "Safe static inspector tiles on launcher") }
                if (inspectedApks.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = AmberTertiary) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Security, null, tint = AmberTertiary, modifier = Modifier.size(20.dp))
                                Text("Tap 'Install APK / HTML' to pick any local APK, ZIP, or HTML5 package through the zero-permission document picker.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(inspectedApks, key = { it.id }) { apk ->
                        ApkCard(apk, onLaunch = { onLaunchApp(apk.packageHint) }, onDelete = { onDeleteInspectedApk(apk) })
                    }
                }
                item { Spacer(Modifier.height(6.dp)); SectionHeader("Installed (${installedApps.size})", "Active container packages") }
                items(installedApps, key = { it.packageName }) { app ->
                    InstalledAppRow(app, onLaunch = { onLaunchApp(app.packageName) }, onUninstall = { onUninstallApp(app.packageName) })
                }
            }
        }
    } else {
        // Compact Phone Layout
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { headerActions() }
            item {
                val sections = listOf("IsoStore (${AppCatalog.storeApps.size})", "Installed (${installedApps.size})", "APKs (${inspectedApks.size})")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sections.size) { idx ->
                        val selected = selectedSection == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .border(1.dp, if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color.Transparent, RoundedCornerShape(50))
                                .clickable { selectedSection = idx }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(sections[idx], style = MaterialTheme.typography.labelLarge, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            when (selectedSection) {
                0 -> item { catalogCards() }
                1 -> items(installedApps, key = { it.packageName }) { app ->
                    InstalledAppRow(app, onLaunch = { onLaunchApp(app.packageName) }, onUninstall = { onUninstallApp(app.packageName) })
                }
                2 -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = AmberTertiary) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Security, null, tint = AmberTertiary, modifier = Modifier.size(20.dp))
                                Text("Picked .apk/.zip files open in the Package Installer and are quarantined as inspectable launcher tiles without executing external native binaries.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    items(inspectedApks, key = { it.id }) { apk ->
                        ApkCard(apk, onLaunch = { onLaunchApp(apk.packageHint) }, onDelete = { onDeleteInspectedApk(apk) })
                    }
                }
            }
        }
    }

    if (showHtmlStudio) {
        HtmlAppStudioDialog(
            onDismiss = { showHtmlStudio = false },
            onInstall = { name, pkg, html, accent ->
                showHtmlStudio = false
                onInstallCustomHtmlApp(name, pkg, html, accent)
            }
        )
    }
}

@Composable
private fun InstalledAppRow(app: InstalledApp, onLaunch: () -> Unit, onUninstall: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            VirtualAppIcon(app.iconKey, app.accentHex, app.appName, size = 44.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(app.appName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    StatusPill(
                        text = if (app.runtimeType == "APK_QUARANTINE") "APK" else if (app.isSystemApp) "SYS" else app.runtimeType.take(5),
                        color = if (app.runtimeType == "APK_QUARANTINE") AmberTertiary else if (app.isSystemApp) CyanSecondary else EmeraldPrimary,
                        showDot = false
                    )
                }
                Text("${app.packageName} • v${app.versionName}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onLaunch) { Icon(Icons.Rounded.OpenInNew, "Launch app", tint = MaterialTheme.colorScheme.primary) }
            if (!app.isSystemApp) {
                IconButton(onClick = onUninstall) { Icon(Icons.Rounded.DeleteOutline, "Uninstall app", tint = RoseError) }
            }
        }
    }
}

@Composable
private fun ApkCard(apk: InspectedApk, onLaunch: () -> Unit, onDelete: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth(), onClick = onLaunch, accentBorder = AmberTertiary) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(apk.fileName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    StatusPill("QUARANTINED", AmberTertiary)
                }
                Text(apk.packageHint, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.DeleteOutline, "Remove", tint = RoseError) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            InfoChip(formatBytes(apk.fileSizeBytes))
            InfoChip("${apk.dexCount} DEX", color = CyanSecondary)
            InfoChip(if (apk.hasSignature) "SIGNED" else "UNSIGNED", color = if (apk.hasSignature) EmeraldPrimary else AmberTertiary)
        }
    }
}

@Composable
private fun HtmlAppStudioDialog(
    onDismiss: () -> Unit,
    onInstall: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Counter Lab") }
    var pkg by remember { mutableStateOf("io.webapp.counter") }
    var html by remember { mutableStateOf(STARTER_WEB_APP_HTML) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Install HTML5 Sandbox App", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("App Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pkg, onValueChange = { pkg = it }, label = { Text("Package ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = html,
                    onValueChange = { html = it },
                    label = { Text("HTML / CSS / JS Source") },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily)
                )
            }
        },
        confirmButton = { Button(onClick = { onInstall(name, pkg, html, "#F59E0B") }) { Text("Install & Sandbox") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
