package com.synnera.core.domain

/**
 * Contract for storing and reading the user's selected in-app language on the device.
 *
 * Language preference is local-only and contains no personal data or secrets.
 */
interface LanguagePreferenceStore {
    fun getLanguage(): AppLanguage
    fun saveLanguage(language: AppLanguage)
}
