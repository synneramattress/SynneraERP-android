package com.synnera.core.common

import android.content.Context
import android.content.SharedPreferences
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.LanguagePreferenceStore

/**
 * Local-only SharedPreferences implementation of [LanguagePreferenceStore].
 *
 * Persists across app restarts, process death, and app updates. Stores only the
 * non-personal language key ("system", "en", "hi", or "gu").
 */
class SharedPreferencesLanguageStore(
    private val preferences: SharedPreferences,
) : LanguagePreferenceStore {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    )

    override fun getLanguage(): AppLanguage {
        val savedKey = preferences.getString(KEY_APP_LANGUAGE, null)
        return AppLanguage.parse(savedKey)
    }

    override fun saveLanguage(language: AppLanguage) {
        preferences.edit()
            .putString(KEY_APP_LANGUAGE, language.storageKey)
            .apply()
    }

    companion object {
        const val PREFS_NAME: String = "synnera_app_preferences"
        const val KEY_APP_LANGUAGE: String = "app_language"
    }
}
