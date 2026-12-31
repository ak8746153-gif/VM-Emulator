package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun parseHexColor(hex: String, fallback: Color = Color(0xFF3DDC84)): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

fun appVectorForKey(key: String): ImageVector = when (key) {
    "files" -> Icons.Rounded.Folder
    "terminal" -> Icons.Rounded.Terminal
    "notes" -> Icons.Rounded.Description
    "browser" -> Icons.Rounded.Language
    "calc" -> Icons.Rounded.Calculate
    "clock" -> Icons.Rounded.AccessTime
    "vault" -> Icons.Rounded.PhotoLibrary
    "settings" -> Icons.Rounded.Settings
    "store" -> Icons.Rounded.ShoppingBag
    "tasks" -> Icons.Rounded.CheckCircle
    "canvas" -> Icons.Rounded.Draw
    "timer" -> Icons.Rounded.Timer
    "converter" -> Icons.Rounded.SwapHoriz
    "snake" -> Icons.Rounded.SportsEsports
    "habits" -> Icons.Rounded.TrackChanges
    "html5" -> Icons.Rounded.Code
    "apk" -> Icons.Rounded.Inventory2
    else -> Icons.Rounded.Android
}

@Composable
fun VirtualAppIcon(
    iconKey: String,
    accentHex: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    cornerRadius: Dp = 16.dp
) {
    val accent = parseHexColor(accentHex)
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.34f),
                        accent.copy(alpha = 0.14f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.32f), accent.copy(alpha = 0.20f))
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = appVectorForKey(iconKey),
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.95f),
            modifier = Modifier.size(size * 0.50f)
        )
    }
}
