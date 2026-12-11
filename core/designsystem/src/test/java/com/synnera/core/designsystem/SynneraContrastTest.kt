package com.synnera.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.synnera.core.designsystem.theme.SynneraDarkColorScheme
import com.synnera.core.designsystem.theme.SynneraDarkExtendedColors
import com.synnera.core.designsystem.theme.SynneraExtendedColors
import com.synnera.core.designsystem.theme.SynneraLightColorScheme
import com.synnera.core.designsystem.theme.SynneraLightExtendedColors
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Verifies WCAG 2.1 contrast ratios across all important foreground/background pairs
 * in both Synnera Light and Dark themes:
 * - Normal text pairs must reach at least 4.5:1.
 * - Large text, icon, and UI outline pairs must reach at least 3.0:1.
 */
class SynneraContrastTest {

    private fun linearizeChannel(channel: Float): Double {
        val c = channel.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun relativeLuminance(color: Color): Double {
        val r = linearizeChannel(color.red)
        val g = linearizeChannel(color.green)
        val b = linearizeChannel(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertSchemeContrast(
        schemeName: String,
        scheme: ColorScheme,
        extended: SynneraExtendedColors,
    ) {
        val textPairs = listOf(
            "onPrimary on primary" to (scheme.onPrimary to scheme.primary),
            "onPrimaryContainer on primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondary on secondary" to (scheme.onSecondary to scheme.secondary),
            "onSecondaryContainer on secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiary on tertiary" to (scheme.onTertiary to scheme.tertiary),
            "onTertiaryContainer on tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
            "onBackground on background" to (scheme.onBackground to scheme.background),
            "onSurface on surface" to (scheme.onSurface to scheme.surface),
            "onSurface on surfaceContainerLow" to (scheme.onSurface to scheme.surfaceContainerLow),
            "onSurface on surfaceContainer" to (scheme.onSurface to scheme.surfaceContainer),
            "onSurface on surfaceContainerHigh" to (scheme.onSurface to scheme.surfaceContainerHigh),
            "onSurfaceVariant on surface" to (scheme.onSurfaceVariant to scheme.surface),
            "onSurfaceVariant on surfaceVariant" to (scheme.onSurfaceVariant to scheme.surfaceVariant),
            "onError on error" to (scheme.onError to scheme.error),
            "onErrorContainer on errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
            "inverseOnSurface on inverseSurface" to (scheme.inverseOnSurface to scheme.inverseSurface),
            "primary on surface" to (scheme.primary to scheme.surface),
            "primary on surfaceContainerLow" to (scheme.primary to scheme.surfaceContainerLow),
            "secondary on surface" to (scheme.secondary to scheme.surface),
            "error on surface" to (scheme.error to scheme.surface),
            "onSuccess on success" to (extended.onSuccess to extended.success),
            "onSuccessContainer on successContainer" to (extended.onSuccessContainer to extended.successContainer),
            "onWarning on warning" to (extended.onWarning to extended.warning),
            "onWarningContainer on warningContainer" to (extended.onWarningContainer to extended.warningContainer),
            "onInfo on info" to (extended.onInfo to extended.info),
            "onInfoContainer on infoContainer" to (extended.onInfoContainer to extended.infoContainer),
            "onBrandGold on brandGold" to (extended.onBrandGold to extended.brandGold),
        )

        for ((label, pair) in textPairs) {
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$schemeName failed 4.5:1 normal-text contrast for '$label': got %.2f:1".format(ratio),
                ratio >= 4.5,
            )
        }

        val uiPairs = listOf(
            "outline on surface" to (scheme.outline to scheme.surface),
            "outline on surfaceContainerLow" to (scheme.outline to scheme.surfaceContainerLow),
        )

        for ((label, pair) in uiPairs) {
            val ratio = contrastRatio(pair.first, pair.second)
            assertTrue(
                "$schemeName failed 3.0:1 UI contrast for '$label': got %.2f:1".format(ratio),
                ratio >= 3.0,
            )
        }
    }

    @Test
    fun `light color scheme and extended colors meet WCAG contrast ratios`() {
        assertSchemeContrast(
            schemeName = "SynneraLight",
            scheme = SynneraLightColorScheme,
            extended = SynneraLightExtendedColors,
        )
    }

    @Test
    fun `dark color scheme and extended colors meet WCAG contrast ratios`() {
        assertSchemeContrast(
            schemeName = "SynneraDark",
            scheme = SynneraDarkColorScheme,
            extended = SynneraDarkExtendedColors,
        )
    }
}
