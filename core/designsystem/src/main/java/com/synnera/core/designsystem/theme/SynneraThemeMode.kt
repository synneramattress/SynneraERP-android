package com.synnera.core.designsystem.theme

import androidx.compose.material3.ColorScheme

/**
 * Supported theme appearance modes for all Synnera apps.
 * Persistence of a user-selected mode will be added later in Part 3.6.
 */
enum class SynneraThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

fun resolveDarkTheme(
    mode: SynneraThemeMode,
    isSystemInDarkTheme: Boolean,
): Boolean = when (mode) {
    SynneraThemeMode.SYSTEM -> isSystemInDarkTheme
    SynneraThemeMode.LIGHT -> false
    SynneraThemeMode.DARK -> true
}

fun resolveColorScheme(
    mode: SynneraThemeMode,
    isSystemInDarkTheme: Boolean,
): ColorScheme = if (resolveDarkTheme(mode, isSystemInDarkTheme)) {
    SynneraDarkColorScheme
} else {
    SynneraLightColorScheme
}

fun resolveExtendedColors(
    mode: SynneraThemeMode,
    isSystemInDarkTheme: Boolean,
): SynneraExtendedColors = if (resolveDarkTheme(mode, isSystemInDarkTheme)) {
    SynneraDarkExtendedColors
} else {
    SynneraLightExtendedColors
}
