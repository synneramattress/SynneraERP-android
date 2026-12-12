package com.synnera.core.common

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import com.synnera.core.domain.AppLanguage
import java.util.Locale

/**
 * Android locale resolution and context-wrapping utilities supporting API 26 to API 36.
 *
 * Always uses the Latin numbering system extension (`-u-nu-latn`) so digits stay 0-9
 * across English, Hindi, and Gujarati while Android loads `values`, `values-hi`, and `values-gu`.
 */
object SynneraLocaleHelper {

    fun currentSystemLanguageTag(): String {
        val systemLocales = Resources.getSystem().configuration.locales
        val primaryLocale = if (!systemLocales.isEmpty) systemLocales[0] else Locale.ENGLISH
        return primaryLocale.toLanguageTag()
    }

    fun resolveLocale(
        language: AppLanguage,
        systemLanguageTag: String = currentSystemLanguageTag(),
    ): Locale {
        val tag = language.effectiveLanguageTag(systemLanguageTag)
        return Locale.forLanguageTag("$tag-IN-u-nu-latn")
    }

    fun applyToProcess(
        language: AppLanguage,
        systemLanguageTag: String = currentSystemLanguageTag(),
    ): Locale {
        val locale = resolveLocale(language = language, systemLanguageTag = systemLanguageTag)
        Locale.setDefault(locale)
        return locale
    }

    /**
     * Creates a configuration-wrapped [Context] whose resources resolve strings in [language]
     * while preserving UI mode (Light/Dark), orientation, screen dimensions, and font scale
     * from [baseConfiguration].
     */
    fun createLocalizedContext(
        baseContext: Context,
        language: AppLanguage,
        baseConfiguration: Configuration = baseContext.resources.configuration,
        systemLanguageTag: String = currentSystemLanguageTag(),
    ): Context {
        val locale = resolveLocale(language = language, systemLanguageTag = systemLanguageTag)
        val updatedConfig = Configuration(baseConfiguration).apply {
            setLocale(locale)
            setLocales(LocaleList(locale))
        }
        return baseContext.createConfigurationContext(updatedConfig)
    }

    /**
     * Wraps an Activity's base context during `attachBaseContext` using the persisted
     * language preference so cold starts and non-Compose resources match immediately.
     */
    fun wrapBaseContext(baseContext: Context): Context {
        val prefs = baseContext.getSharedPreferences(
            SharedPreferencesLanguageStore.PREFS_NAME,
            Context.MODE_PRIVATE,
        )
        val savedLanguage = AppLanguage.parse(
            prefs.getString(SharedPreferencesLanguageStore.KEY_APP_LANGUAGE, null),
        )
        applyToProcess(savedLanguage)
        return createLocalizedContext(
            baseContext = baseContext,
            language = savedLanguage,
        )
    }
}
