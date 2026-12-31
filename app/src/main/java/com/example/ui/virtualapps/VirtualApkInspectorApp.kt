package com.example.ui.virtualapps

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.InspectedApk
import com.example.data.model.formatBytes
import com.example.ui.components.GlassCard
import com.example.ui.components.InfoChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError

@Composable
fun VirtualApkInspectorApp(
    apk: InspectedApk?,
    onUninstall: () -> Unit
) {
    if (apk == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text("Quarantined APK record not found.", color = Color.White.copy(alpha = 0.7f))
        }
        return
    }

    var search by remember { mutableStateOf("") }
    val parsedEntries = remember(apk.topEntries, search) {
        apk.topEntries.lines()
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split("|")
                val path = parts.firstOrNull().orEmpty()
                val size = parts.getOrNull(1)?.toLongOrNull() ?: 0L
                path to size
            }
            .filter { (path, _) -> search.isBlank() || path.contains(search, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = AmberTertiary) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Shield, null, tint = AmberTertiary, modifier = Modifier.size(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill("QUARANTINED STATIC APK", AmberTertiary)
                        Text(
                            "This package is stored inside the container for static inspection. External .dex and native .so code are blocked from executing to protect the host Android OS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(apk.fileName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(
                    apk.packageHint,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = CyanSecondary
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoChip(formatBytes(apk.fileSizeBytes), color = Color.White)
                    InfoChip("${apk.dexCount} DEX", color = CyanSecondary)
                    InfoChip("${apk.entryCount} entries", color = Color.White)
                    InfoChip(if (apk.hasSignature) "SIGNED" else "UNSIGNED", color = if (apk.hasSignature) EmeraldPrimary else AmberTertiary)
                }
                Spacer(Modifier.height(8.dp))
                Text("Native ABIs: ${apk.nativeAbis}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                Text("Manifest: ${if (apk.hasManifest) "${apk.manifestBytes} B" else "Missing"} • resources.arsc: ${if (apk.hasResourcesArsc) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(6.dp))
                Text(
                    "SHA-256: ${apk.sha256}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = EmeraldPrimary
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter archive entries...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(parsedEntries) { (path, size) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = path,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (size > 0L) formatBytes(size) else "",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = CyanSecondary
                )
            }
        }

        item {
            Button(
                onClick = onUninstall,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoseError.copy(alpha = 0.22f), contentColor = RoseError)
            ) {
                Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Uninstall Quarantined Package")
            }
        }
    }
}
