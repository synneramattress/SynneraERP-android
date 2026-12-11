package com.synnera.core.designsystem.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Single theme entry point shared by all four Synnera Android applications.
 *
 * Brand colors remain fixed (no Android dynamic color). Supports SYSTEM, LIGHT, and DARK
 * modes and keeps edge-to-edge status and navigation bar icons readable in both modes.
 */
@Composable
fun SynneraTheme(
    mode: SynneraThemeMode = SynneraThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = resolveDarkTheme(mode = mode, isSystemInDarkTheme = systemDark)
    val colorScheme = resolveColorScheme(mode = mode, isSystemInDarkTheme = systemDark)
    val extendedColors = resolveExtendedColors(mode = mode, isSystemInDarkTheme = systemDark)
    val spacing = SynneraSpacing()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDarkTheme
            insetsController.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    CompositionLocalProvider(
        LocalSynneraExtendedColors provides extendedColors,
        LocalSynneraSpacing provides spacing,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SynneraTypography,
            shapes = SynneraShapes,
            content = content,
        )
    }
}

object SynneraTheme {
    val extendedColors: SynneraExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSynneraExtendedColors.current

    val spacing: SynneraSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSynneraSpacing.current
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
