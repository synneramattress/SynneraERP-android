package com.synnera.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalSynneraExtendedColors = staticCompositionLocalOf { LightSynneraExtendedColors }

/**
 * Unified Material 3 theme for all four Synnera Mattress LLP Android applications.
 * Uses the Synnera brand palette (#330066 royal purple and #FFD700 gold) directly
 * so brand identity stays consistent across every device.
 */
@Composable
fun SynneraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SynneraDarkColorScheme else SynneraLightColorScheme
    val extendedColors = if (darkTheme) DarkSynneraExtendedColors else LightSynneraExtendedColors

    CompositionLocalProvider(LocalSynneraExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SynneraTypography,
            shapes = SynneraShapes,
            content = content,
        )
    }
}

object SynneraThemeTokens {
    val extendedColors: SynneraExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSynneraExtendedColors.current
}
