package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.StudioThemeMode

val LocalIsLightGlass = compositionLocalOf { false }

private val IsoDroidDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = CyanSecondary,
    onSecondary = CyanOnSecondary,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanOnContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    error = RoseError,
    onError = RoseOnError,
    errorContainer = RoseContainer,
    onErrorContainer = RoseOnContainer,
    background = ObsidianDeep,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = ObsidianContainerLow,
    surfaceContainer = ObsidianContainer,
    surfaceContainerHigh = ObsidianContainerHigh,
    surfaceContainerHighest = ObsidianContainerHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineSubtle
)

private val IsoDroidLightColorScheme = lightColorScheme(
    primary = FrostEmeraldPrimary,
    onPrimary = FrostEmeraldOnPrimary,
    primaryContainer = FrostEmeraldContainer,
    onPrimaryContainer = FrostEmeraldOnContainer,
    secondary = FrostCyanSecondary,
    onSecondary = FrostCyanOnSecondary,
    secondaryContainer = FrostCyanContainer,
    onSecondaryContainer = FrostCyanOnContainer,
    tertiary = FrostAmberTertiary,
    onTertiary = FrostAmberOnTertiary,
    tertiaryContainer = FrostAmberContainer,
    onTertiaryContainer = FrostAmberOnContainer,
    error = FrostRoseError,
    onError = FrostRoseOnError,
    errorContainer = FrostRoseContainer,
    onErrorContainer = FrostRoseOnContainer,
    background = FrostDeep,
    onBackground = FrostTextPrimary,
    surface = FrostSurface,
    onSurface = FrostTextPrimary,
    surfaceVariant = FrostContainer,
    onSurfaceVariant = FrostTextSecondary,
    surfaceContainerLowest = FrostDeep,
    surfaceContainerLow = FrostContainerLow,
    surfaceContainer = FrostContainer,
    surfaceContainerHigh = FrostContainerHigh,
    surfaceContainerHighest = FrostContainerHighest,
    outline = FrostOutline,
    outlineVariant = FrostOutlineSubtle
)

val IsoDroidShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun IsoDroidTheme(
    themeMode: StudioThemeMode = StudioThemeMode.DARK_GLASS,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val isLight = themeMode == StudioThemeMode.LIGHT_GLASS
    val colorScheme = when (themeMode) {
        StudioThemeMode.LIGHT_GLASS -> IsoDroidLightColorScheme
        StudioThemeMode.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) dynamicDarkColorScheme(context)
            else IsoDroidDarkColorScheme
        }
        StudioThemeMode.DARK_GLASS -> IsoDroidDarkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLight
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = isLight
            }
        }
    }

    CompositionLocalProvider(LocalIsLightGlass provides isLight) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = IsoDroidTypography,
            shapes = IsoDroidShapes,
            content = content
        )
    }
}
