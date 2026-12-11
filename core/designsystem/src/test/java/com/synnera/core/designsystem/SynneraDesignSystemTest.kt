package com.synnera.core.designsystem

import androidx.compose.ui.graphics.Color
import com.synnera.core.designsystem.theme.SynneraBrandColors
import org.junit.Assert.assertEquals
import org.junit.Test

class SynneraDesignSystemTest {

    @Test
    fun `brand color tokens match official Synnera palette`() {
        assertEquals(Color(0xFF330066), SynneraBrandColors.RoyalPurple)
        assertEquals(Color(0xFFFFD700), SynneraBrandColors.LuminousGold)
        assertEquals("#330066", SynneraBrandColors.PRIMARY_PURPLE_HEX)
        assertEquals("#FFD700", SynneraBrandColors.GOLD_HEX)
    }

    @Test
    fun `brand tagline and company name match Synnera specification`() {
        assertEquals("Let your Life Flow", SynneraBrandColors.TAGLINE)
        assertEquals("Synnera Mattress LLP", SynneraBrandColors.COMPANY_NAME)
    }
}
