package com.synnera.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Official Synnera Mattress LLP brand anchor colors
val SynneraBrandPurple = Color(0xFF330066)
val SynneraBrandGold = Color(0xFFFFD700)
val SynneraOnGoldInk = Color(0xFF1E0B33)

// Light theme palette (Royal Purple #330066 primary + Gold #FFD700 accent)
val SynneraLightColorScheme = lightColorScheme(
    primary = SynneraBrandPurple,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE0FF),
    onPrimaryContainer = Color(0xFF24004D),
    secondary = Color(0xFF735C00),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = SynneraBrandGold,
    onSecondaryContainer = SynneraOnGoldInk,
    tertiary = Color(0xFF5E2D79),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5DBFF),
    onTertiaryContainer = Color(0xFF32094A),
    background = Color(0xFFFAF8FC),
    onBackground = Color(0xFF1B1622),
    surface = Color(0xFFFAF8FC),
    onSurface = Color(0xFF1B1622),
    surfaceVariant = Color(0xFFEAE3F2),
    onSurfaceVariant = Color(0xFF453B52),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F0F9),
    surfaceContainer = Color(0xFFEFEAF5),
    surfaceContainerHigh = Color(0xFFE9E3F0),
    surfaceContainerHighest = Color(0xFFE3DCEB),
    outline = Color(0xFF6D617C),
    outlineVariant = Color(0xFFCCC2D8),
    inverseSurface = Color(0xFF2E2836),
    inverseOnSurface = Color(0xFFF4EFFA),
    inversePrimary = Color(0xFFD3B4FF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
)

// Dark theme palette (Luminous tone of #330066 purple + Gold #FFD700 accent)
val SynneraDarkColorScheme = darkColorScheme(
    primary = Color(0xFFD3B4FF),
    onPrimary = Color(0xFF24004D),
    primaryContainer = Color(0xFF4B1D7D),
    onPrimaryContainer = Color(0xFFF2E7FF),
    secondary = SynneraBrandGold,
    onSecondary = SynneraOnGoldInk,
    secondaryContainer = Color(0xFF574500),
    onSecondaryContainer = Color(0xFFFFE87A),
    tertiary = Color(0xFFE4B5FF),
    onTertiary = Color(0xFF360E4E),
    tertiaryContainer = Color(0xFF4E2366),
    onTertiaryContainer = Color(0xFFF8E5FF),
    background = Color(0xFF131018),
    onBackground = Color(0xFFECE6F2),
    surface = Color(0xFF131018),
    onSurface = Color(0xFFECE6F2),
    surfaceVariant = Color(0xFF3A3245),
    onSurfaceVariant = Color(0xFFD2C8DE),
    surfaceContainerLowest = Color(0xFF0E0B12),
    surfaceContainerLow = Color(0xFF1B1722),
    surfaceContainer = Color(0xFF211C29),
    surfaceContainerHigh = Color(0xFF2B2534),
    surfaceContainerHighest = Color(0xFF362F41),
    outline = Color(0xFF9B8FA9),
    outlineVariant = Color(0xFF4B4258),
    inverseSurface = Color(0xFFECE6F2),
    inverseOnSurface = Color(0xFF2A2433),
    inversePrimary = SynneraBrandPurple,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF560705),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

/**
 * Extra semantic status colors shared across all Synnera apps for order, payment,
 * and workflow status indicators.
 */
@Immutable
data class SynneraExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val brandGold: Color,
    val onBrandGold: Color,
)

val SynneraLightExtendedColors = SynneraExtendedColors(
    success = Color(0xFF146C2E),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD3F5DC),
    onSuccessContainer = Color(0xFF063815),
    warning = Color(0xFF8A4F00),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFFEBCC),
    onWarningContainer = Color(0xFF3B2000),
    info = Color(0xFF0E5A9C),
    onInfo = Color(0xFFFFFFFF),
    infoContainer = Color(0xFFD6ECFF),
    onInfoContainer = Color(0xFF00284D),
    brandGold = SynneraBrandGold,
    onBrandGold = SynneraOnGoldInk,
)

val SynneraDarkExtendedColors = SynneraExtendedColors(
    success = Color(0xFF7ADFA0),
    onSuccess = Color(0xFF003816),
    successContainer = Color(0xFF0D5324),
    onSuccessContainer = Color(0xFFD3F5DC),
    warning = Color(0xFFFFC15E),
    onWarning = Color(0xFF3D2200),
    warningContainer = Color(0xFF663B00),
    onWarningContainer = Color(0xFFFFEBCC),
    info = Color(0xFF87C7FF),
    onInfo = Color(0xFF002D54),
    infoContainer = Color(0xFF09457A),
    onInfoContainer = Color(0xFFD6ECFF),
    brandGold = SynneraBrandGold,
    onBrandGold = SynneraOnGoldInk,
)

val LocalSynneraExtendedColors = staticCompositionLocalOf { SynneraLightExtendedColors }
