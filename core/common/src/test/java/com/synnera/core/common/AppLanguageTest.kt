package com.synnera.core.common

import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.LanguagePreferenceStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppLanguageTest {

    @Test
    fun languageTagAndStorageKeysMatchSpecification() {
        assertEquals("system", AppLanguage.SYSTEM.storageKey)
        assertNull(AppLanguage.SYSTEM.languageTag)

        assertEquals("en", AppLanguage.ENGLISH.storageKey)
        assertEquals("en", AppLanguage.ENGLISH.languageTag)

        assertEquals("hi", AppLanguage.HINDI.storageKey)
        assertEquals("hi", AppLanguage.HINDI.languageTag)

        assertEquals("gu", AppLanguage.GUJARATI.storageKey)
        assertEquals("gu", AppLanguage.GUJARATI.languageTag)
    }

    @Test
    fun parseHandlesKnownTagsVariantsAndSafeDefaults() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.parse("en"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.parse("EN-IN"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.parse("english"))

        assertEquals(AppLanguage.HINDI, AppLanguage.parse("hi"))
        assertEquals(AppLanguage.HINDI, AppLanguage.parse("hi_IN"))
        assertEquals(AppLanguage.HINDI, AppLanguage.parse("Hindi"))

        assertEquals(AppLanguage.GUJARATI, AppLanguage.parse("gu"))
        assertEquals(AppLanguage.GUJARATI, AppLanguage.parse("gu-IN"))
        assertEquals(AppLanguage.GUJARATI, AppLanguage.parse("GUJARATI"))

        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse("system"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse("   "))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse("fr-FR"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.parse("unknown_value"))
    }

    @Test
    fun systemDefaultFollowsSupportedLanguagesAndFallsBackToEnglishForUnsupported() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective("en-IN"))
        assertEquals("en", AppLanguage.SYSTEM.effectiveLanguageTag("en-US"))

        assertEquals(AppLanguage.HINDI, AppLanguage.SYSTEM.resolveEffective("hi-IN"))
        assertEquals("hi", AppLanguage.SYSTEM.effectiveLanguageTag("hi"))

        assertEquals(AppLanguage.GUJARATI, AppLanguage.SYSTEM.resolveEffective("gu-IN"))
        assertEquals("gu", AppLanguage.SYSTEM.effectiveLanguageTag("gu"))

        // Unsupported phone languages fall back to English
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective("mr-IN"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective("fr-FR"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective("ja-JP"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective(null))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.SYSTEM.resolveEffective(""))
    }

    @Test
    fun explicitLanguageOverridesSystemLanguage() {
        assertEquals(AppLanguage.GUJARATI, AppLanguage.GUJARATI.resolveEffective("hi-IN"))
        assertEquals(AppLanguage.HINDI, AppLanguage.HINDI.resolveEffective("en-US"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.ENGLISH.resolveEffective("gu-IN"))
    }

    @Test
    fun controllerPersistsAndRestoresChoiceThroughStore() {
        val fakeStore = FakeLanguagePreferenceStore()
        val applied = mutableListOf<AppLanguage>()

        val controller1 = AppLanguageController(
            store = fakeStore,
            applyLocale = { applied += it },
        )
        assertEquals(AppLanguage.SYSTEM, controller1.language.value)
        assertEquals(listOf(AppLanguage.SYSTEM), applied)

        controller1.setLanguage(AppLanguage.GUJARATI)
        assertEquals(AppLanguage.GUJARATI, controller1.language.value)
        assertEquals(AppLanguage.GUJARATI, fakeStore.saved)

        // Simulate app restart with a fresh controller reading the same store
        val controller2 = AppLanguageController(
            store = fakeStore,
            applyLocale = { applied += it },
        )
        assertEquals(AppLanguage.GUJARATI, controller2.language.value)
        assertEquals(listOf(AppLanguage.SYSTEM, AppLanguage.GUJARATI, AppLanguage.GUJARATI), applied)
    }

    private class FakeLanguagePreferenceStore : LanguagePreferenceStore {
        var saved: AppLanguage = AppLanguage.SYSTEM
        override fun getLanguage(): AppLanguage = saved
        override fun saveLanguage(language: AppLanguage) {
            saved = language
        }
    }
}
