package com.synnera.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.theme.SynneraBrandGold
import com.synnera.core.designsystem.theme.SynneraBrandPurple
import com.synnera.core.designsystem.theme.SynneraDarkColorScheme
import com.synnera.core.designsystem.theme.SynneraDarkExtendedColors
import com.synnera.core.designsystem.theme.SynneraLightColorScheme
import com.synnera.core.designsystem.theme.SynneraLightExtendedColors
import com.synnera.core.designsystem.theme.SynneraSpacing
import com.synnera.core.designsystem.theme.SynneraThemeMode
import com.synnera.core.designsystem.theme.SynneraTypography
import com.synnera.core.designsystem.theme.resolveColorScheme
import com.synnera.core.designsystem.theme.resolveDarkTheme
import com.synnera.core.designsystem.theme.resolveExtendedColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SynneraThemeTest {

    @Test
    fun `LIGHT mode always returns light color scheme and extended colors`() {
        assertFalse(resolveDarkTheme(SynneraThemeMode.LIGHT, isSystemInDarkTheme = false))
        assertFalse(resolveDarkTheme(SynneraThemeMode.LIGHT, isSystemInDarkTheme = true))

        assertEquals(SynneraLightColorScheme, resolveColorScheme(SynneraThemeMode.LIGHT, isSystemInDarkTheme = false))
        assertEquals(SynneraLightColorScheme, resolveColorScheme(SynneraThemeMode.LIGHT, isSystemInDarkTheme = true))
        assertEquals(SynneraLightExtendedColors, resolveExtendedColors(SynneraThemeMode.LIGHT, isSystemInDarkTheme = true))
    }

    @Test
    fun `DARK mode always returns dark color scheme and extended colors`() {
        assertTrue(resolveDarkTheme(SynneraThemeMode.DARK, isSystemInDarkTheme = false))
        assertTrue(resolveDarkTheme(SynneraThemeMode.DARK, isSystemInDarkTheme = true))

        assertEquals(SynneraDarkColorScheme, resolveColorScheme(SynneraThemeMode.DARK, isSystemInDarkTheme = false))
        assertEquals(SynneraDarkColorScheme, resolveColorScheme(SynneraThemeMode.DARK, isSystemInDarkTheme = true))
        assertEquals(SynneraDarkExtendedColors, resolveExtendedColors(SynneraThemeMode.DARK, isSystemInDarkTheme = false))
    }

    @Test
    fun `SYSTEM mode follows the device dark mode flag`() {
        assertFalse(resolveDarkTheme(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = false))
        assertTrue(resolveDarkTheme(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = true))

        assertEquals(SynneraLightColorScheme, resolveColorScheme(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = false))
        assertEquals(SynneraDarkColorScheme, resolveColorScheme(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = true))
        assertEquals(SynneraLightExtendedColors, resolveExtendedColors(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = false))
        assertEquals(SynneraDarkExtendedColors, resolveExtendedColors(SynneraThemeMode.SYSTEM, isSystemInDarkTheme = true))
    }

    @Test
    fun `brand color anchors, spacing tokens, and system typography match Synnera spec`() {
        assertEquals(Color(0xFF330066), SynneraBrandPurple)
        assertEquals(Color(0xFF330066), SynneraLightColorScheme.primary)
        assertEquals(Color(0xFFFFD700), SynneraBrandGold)
        assertEquals(Color(0xFFFFD700), SynneraLightColorScheme.secondaryContainer)
        assertEquals(Color(0xFFFFD700), SynneraDarkColorScheme.secondary)

        val spacing = SynneraSpacing()
        assertEquals(4.dp, spacing.extraSmall)
        assertEquals(8.dp, spacing.small)
        assertEquals(12.dp, spacing.medium)
        assertEquals(16.dp, spacing.large)
        assertEquals(24.dp, spacing.extraLarge)
        assertEquals(32.dp, spacing.xxl)

        assertEquals(FontFamily.Default, SynneraTypography.headlineMedium.fontFamily)
        assertEquals(FontFamily.Default, SynneraTypography.bodyMedium.fontFamily)
        assertEquals(FontFamily.Default, SynneraTypography.labelLarge.fontFamily)
    }
}
