package com.synnera.core.common

import android.content.Context
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.LanguagePreferenceStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds and updates the active [AppLanguage] reactively so Compose UI re-draws
 * immediately when the user switches language without restarting the Activity.
 */
class AppLanguageController(
    private val store: LanguagePreferenceStore,
    private val applyLocale: (AppLanguage) -> Unit = { SynneraLocaleHelper.applyToProcess(it) },
) {
    private val _language = MutableStateFlow(store.getLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    init {
        applyLocale(_language.value)
    }

    fun setLanguage(newLanguage: AppLanguage) {
        store.saveLanguage(newLanguage)
        applyLocale(newLanguage)
        _language.value = newLanguage
    }

    companion object {
        fun create(context: Context): AppLanguageController =
            AppLanguageController(SharedPreferencesLanguageStore(context))
    }
}
