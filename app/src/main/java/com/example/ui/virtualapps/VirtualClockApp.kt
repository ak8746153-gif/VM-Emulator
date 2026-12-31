package com.example.ui.virtualapps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseError
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun VirtualClockApp() {
    var tab by remember { mutableIntStateOf(0) } // 0 = World, 1 = Timer, 2 = Stopwatch
    var nowMs by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("World", "Timer", "Stopwatch").forEachIndexed { idx, label ->
                val selected = tab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) EmeraldPrimary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                        .border(1.dp, if (selected) EmeraldPrimary else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                        .clickable { tab = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) EmeraldPrimary else Color.White)
                }
            }
        }

        when (tab) {
            0 -> {
                val zones = listOf(
                    "Local Device" to TimeZone.getDefault(),
                    "UTC" to TimeZone.getTimeZone("UTC"),
                    "San Francisco" to TimeZone.getTimeZone("America/Los_Angeles"),
                    "London" to TimeZone.getTimeZone("Europe/London"),
                    "Tokyo" to TimeZone.getTimeZone("Asia/Tokyo")
                )
                zones.forEach { (city, tz) ->
                    val fmt = SimpleDateFormat("HH:mm:ss", Locale.US).apply { timeZone = tz }
                    val dayFmt = SimpleDateFormat("EEE, MMM d", Locale.US).apply { timeZone = tz }
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(city, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text(dayFmt.format(Date(nowMs)), style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            }
                            Text(
                                fmt.format(Date(nowMs)),
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (city == "Local Device") EmeraldPrimary else CyanSecondary
                            )
                        }
                    }
                }
            }

            1 -> {
                var remainingSec by remember { mutableIntStateOf(60) }
                var running by remember { mutableStateOf(false) }
                LaunchedEffect(running) {
                    while (running && remainingSec > 0) {
                        delay(1000L)
                        remainingSec--
                        if (remainingSec == 0) running = false
                    }
                }
                val mins = remainingSec / 60
                val secs = remainingSec % 60
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        String.format(Locale.US, "%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 54.sp
                        ),
                        color = if (remainingSec == 0) RoseError else AmberTertiary
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30 to "+30s", 60 to "1m", 300 to "5m").forEach { (sec, label) ->
                            FilledTonalButton(onClick = { running = false; remainingSec = sec }) { Text(label) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { if (remainingSec > 0) running = !running }) {
                            Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (running) "Pause" else "Start")
                        }
                        IconButton(onClick = { running = false; remainingSec = 60 }) {
                            Icon(Icons.Rounded.Refresh, "Reset timer", tint = RoseError)
                        }
                    }
                }
            }

            2 -> VirtualChronoApp()
        }
    }
}
