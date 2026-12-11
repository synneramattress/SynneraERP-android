package com.synnera.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Official Synnera Mattress LLP brand color tokens.
 *
 * Primary Royal Purple: #330066
 * Luminous Brand Gold:  #FFD700
 */
object SynneraBrandColors {
    const val PRIMARY_PURPLE_HEX: String = "#330066"
    const val GOLD_HEX: String = "#FFD700"
    const val TAGLINE: String = "Let your Life Flow"
    const val COMPANY_NAME: String = "Synnera Mattress LLP"

    val RoyalPurple = Color(0xFF330066)
    val DeepVelvetPurple = Color(0xFF1F0040)
    val PlumAccent = Color(0xFF56238C)
    val SoftLilac = Color(0xFFEBDDFB)
    val SoftOrchid = Color(0xFFD5B6FF)

    val LuminousGold = Color(0xFFFFD700)
    val WarmGoldContainer = Color(0xFFFFF3C2)
    val AntiqueGold = Color(0xFF7A5F00)
    val DeepGoldInk = Color(0xFF3A2C00)

    // Light neutrals
    val SilkCanvasLight = Color(0xFFFAF8FC)
    val PureIvory = Color(0xFFFFFFFF)
    val MistSurfaceLow = Color(0xFFF4EFF9)
    val MistSurfaceHigh = Color(0xFFECE4F5)
    val InkPrimaryLight = Color(0xFF1B1226)
    val InkSecondaryLight = Color(0xFF514461)
    val HairlineLight = Color(0xFFD7CAE6)

    // Dark neutrals
    val MidnightVelvet = Color(0xFF110A1C)
    val VelvetSurfaceLow = Color(0xFF1A1128)
    val VelvetSurface = Color(0xFF231736)
    val VelvetSurfaceHigh = Color(0xFF2E2046)
    val InkPrimaryDark = Color(0xFFF6F1FC)
    val InkSecondaryDark = Color(0xFFCBBCD9)
    val HairlineDark = Color(0xFF43325C)

    // Semantic status accents
    val SuccessGreen = Color(0xFF157347)
    val SuccessContainerLight = Color(0xFFDDF5E8)
    val SuccessGreenDark = Color(0xFF75D9A5)
    val SuccessContainerDark = Color(0xFF0E3D27)

    val PendingAmber = Color(0xFF8A5A00)
    val PendingContainerLight = Color(0xFFFFF1D6)
    val PendingAmberDark = Color(0xFFFFCF70)
    val PendingContainerDark = Color(0xFF452E00)

    val ErrorRed = Color(0xFFB3261E)
    val ErrorContainerLight = Color(0xFFF9DEDC)
    val ErrorRedDark = Color(0xFFF2B8B5)
    val ErrorContainerDark = Color(0xFF8C1D18)
}

@Immutable
data class SynneraExtendedColors(
    val brandPurple: Color,
    val brandDeepPurple: Color,
    val brandGold: Color,
    val onBrandGold: Color,
    val statusReady: Color,
    val statusReadyContainer: Color,
    val statusPending: Color,
    val statusPendingContainer: Color,
)

val LightSynneraExtendedColors = SynneraExtendedColors(
    brandPurple = SynneraBrandColors.RoyalPurple,
    brandDeepPurple = SynneraBrandColors.DeepVelvetPurple,
    brandGold = SynneraBrandColors.LuminousGold,
    onBrandGold = SynneraBrandColors.DeepGoldInk,
    statusReady = SynneraBrandColors.SuccessGreen,
    statusReadyContainer = SynneraBrandColors.SuccessContainerLight,
    statusPending = SynneraBrandColors.PendingAmber,
    statusPendingContainer = SynneraBrandColors.PendingContainerLight,
)

val DarkSynneraExtendedColors = SynneraExtendedColors(
    brandPurple = SynneraBrandColors.RoyalPurple,
    brandDeepPurple = SynneraBrandColors.DeepVelvetPurple,
    brandGold = SynneraBrandColors.LuminousGold,
    onBrandGold = SynneraBrandColors.DeepGoldInk,
    statusReady = SynneraBrandColors.SuccessGreenDark,
    statusReadyContainer = SynneraBrandColors.SuccessContainerDark,
    statusPending = SynneraBrandColors.PendingAmberDark,
    statusPendingContainer = SynneraBrandColors.PendingContainerDark,
)

val SynneraLightColorScheme = lightColorScheme(
    primary = SynneraBrandColors.RoyalPurple,
    onPrimary = Color.White,
    primaryContainer = SynneraBrandColors.SoftLilac,
    onPrimaryContainer = SynneraBrandColors.DeepVelvetPurple,
    secondary = SynneraBrandColors.AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = SynneraBrandColors.WarmGoldContainer,
    onSecondaryContainer = SynneraBrandColors.DeepGoldInk,
    tertiary = SynneraBrandColors.PlumAccent,
    onTertiary = Color.White,
    tertiaryContainer = SynneraBrandColors.MistSurfaceHigh,
    onTertiaryContainer = SynneraBrandColors.RoyalPurple,
    background = SynneraBrandColors.SilkCanvasLight,
    onBackground = SynneraBrandColors.InkPrimaryLight,
    surface = SynneraBrandColors.PureIvory,
    onSurface = SynneraBrandColors.InkPrimaryLight,
    surfaceVariant = SynneraBrandColors.MistSurfaceLow,
    onSurfaceVariant = SynneraBrandColors.InkSecondaryLight,
    surfaceContainerLowest = SynneraBrandColors.PureIvory,
    surfaceContainerLow = SynneraBrandColors.SilkCanvasLight,
    surfaceContainer = SynneraBrandColors.MistSurfaceLow,
    surfaceContainerHigh = SynneraBrandColors.MistSurfaceHigh,
    outline = SynneraBrandColors.HairlineLight,
    outlineVariant = SynneraBrandColors.MistSurfaceHigh,
    error = SynneraBrandColors.ErrorRed,
    onError = Color.White,
    errorContainer = SynneraBrandColors.ErrorContainerLight,
    onErrorContainer = Color(0xFF410E0B),
)

val SynneraDarkColorScheme = darkColorScheme(
    primary = SynneraBrandColors.SoftOrchid,
    onPrimary = SynneraBrandColors.DeepVelvetPurple,
    primaryContainer = SynneraBrandColors.RoyalPurple,
    onPrimaryContainer = SynneraBrandColors.SoftLilac,
    secondary = SynneraBrandColors.LuminousGold,
    onSecondary = SynneraBrandColors.DeepGoldInk,
    secondaryContainer = Color(0xFF4A3900),
    onSecondaryContainer = SynneraBrandColors.WarmGoldContainer,
    tertiary = Color(0xFFC499FF),
    onTertiary = SynneraBrandColors.DeepVelvetPurple,
    tertiaryContainer = SynneraBrandColors.PlumAccent,
    onTertiaryContainer = SynneraBrandColors.SoftLilac,
    background = SynneraBrandColors.MidnightVelvet,
    onBackground = SynneraBrandColors.InkPrimaryDark,
    surface = SynneraBrandColors.VelvetSurfaceLow,
    onSurface = SynneraBrandColors.InkPrimaryDark,
    surfaceVariant = SynneraBrandColors.VelvetSurface,
    onSurfaceVariant = SynneraBrandColors.InkSecondaryDark,
    surfaceContainerLowest = SynneraBrandColors.MidnightVelvet,
    surfaceContainerLow = SynneraBrandColors.VelvetSurfaceLow,
    surfaceContainer = SynneraBrandColors.VelvetSurface,
    surfaceContainerHigh = SynneraBrandColors.VelvetSurfaceHigh,
    outline = SynneraBrandColors.HairlineDark,
    outlineVariant = SynneraBrandColors.VelvetSurfaceHigh,
    error = SynneraBrandColors.ErrorRedDark,
    onError = Color(0xFF601410),
    errorContainer = SynneraBrandColors.ErrorContainerDark,
    onErrorContainer = SynneraBrandColors.ErrorContainerLight,
)
