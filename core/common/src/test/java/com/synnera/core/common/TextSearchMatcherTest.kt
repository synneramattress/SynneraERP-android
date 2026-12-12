package com.synnera.core.common

import com.synnera.core.domain.TextSearchMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSearchMatcherTest {

    @Test
    fun emptyOrBlankQueryMatchesEverything() {
        assertTrue(TextSearchMatcher.matches("", "Synnera Ortho Plus"))
        assertTrue(TextSearchMatcher.matches("   ", "Synnera Ortho Plus"))
        assertTrue(TextSearchMatcher.matches(null, "Synnera Ortho Plus"))
        assertTrue(TextSearchMatcher.matches("", null))
    }

    @Test
    fun matchingIsCaseInsensitiveAndIgnoresExtraSpaces() {
        assertTrue(TextSearchMatcher.matches("  ORTHO   plus  ", "Synnera Ortho Plus 72x36"))
        assertTrue(TextSearchMatcher.matches("plus ortho", "Synnera Ortho Plus 72x36"))
        assertFalse(TextSearchMatcher.matches("ortho memory", "Synnera Ortho Plus 72x36"))
        assertFalse(TextSearchMatcher.matches("ortho", null))
    }

    @Test
    fun matchingSupportsHindiAndGujaratiScripts() {
        assertTrue(TextSearchMatcher.matches("स्प्रिंग  मैट्रेस", "सिनेरा पॉकेट स्प्रिंग मैट्रेस"))
        assertFalse(TextSearchMatcher.matches("स्प्रिंग फोम", "सिनेरा पॉकेट स्प्रिंग मैट्रेस"))

        assertTrue(TextSearchMatcher.matches("સ્પ્રિંગ   ગાદલું", "સિનેરા પોકેટ સ્પ્રિંગ ગાદલું"))
        assertFalse(TextSearchMatcher.matches("સ્પ્રિંગ ફોમ", "સિનેરા પોકેટ સ્પ્રિંગ ગાદલું"))
    }

    @Test
    fun filterListFiltersUsingTextSelectorLambda() {
        data class SampleItem(val id: Int, val name: String, val city: String)

        val items = listOf(
            SampleItem(1, "Royal Comfort Ortho", "Morbi"),
            SampleItem(2, "Dream Pocket Spring", "Rajkot"),
            SampleItem(3, "सिनेरा ऑर्थो मैट्रेस", "अहमदाबाद"),
            SampleItem(4, "સિનેરા ઓર્થો ગાદલું", "મોરબી"),
        )

        assertEquals(items, TextSearchMatcher.filterList(items, "  ") { "${it.name} ${it.city}" })

        val morbiOrtho = TextSearchMatcher.filterList(items, "morbi ortho") { "${it.name} ${it.city}" }
        assertEquals(listOf(1), morbiOrtho.map { it.id })

        val hindiMatch = TextSearchMatcher.filterList(items, "ऑर्थो अहमदाबाद") { "${it.name} ${it.city}" }
        assertEquals(listOf(3), hindiMatch.map { it.id })

        val gujaratiMatch = TextSearchMatcher.filterList(items, "ગાદલું મોરબી") { "${it.name} ${it.city}" }
        assertEquals(listOf(4), gujaratiMatch.map { it.id })
    }
}
