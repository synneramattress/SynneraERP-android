package com.synnera.core.domain

/**
 * Supported in-app language choices shared across all four Synnera Android apps.
 *
 * - [SYSTEM] follows the device language when it is English, Hindi, or Gujarati,
 *   and falls back to English for any other device language.
 * - Numbers, amounts, and dates always use Latin digits (0-9).
 */
enum class AppLanguage(
    val storageKey: String,
    val languageTag: String?,
) {
    SYSTEM(storageKey = "system", languageTag = null),
    ENGLISH(storageKey = "en", languageTag = "en"),
    HINDI(storageKey = "hi", languageTag = "hi"),
    GUJARATI(storageKey = "gu", languageTag = "gu"),
    ;

    /**
     * Resolves [SYSTEM] against the device's current language tag.
     * Always returns a concrete language ([ENGLISH], [HINDI], or [GUJARATI]).
     */
    fun resolveEffective(systemLanguageTag: String?): AppLanguage = when (this) {
        SYSTEM -> fromSystemLanguageTag(systemLanguageTag)
        ENGLISH, HINDI, GUJARATI -> this
    }

    /**
     * Returns the concrete BCP-47 primary language tag ("en", "hi", or "gu") to apply.
     */
    fun effectiveLanguageTag(systemLanguageTag: String?): String =
        requireNotNull(resolveEffective(systemLanguageTag).languageTag)

    companion object {
        /**
         * Parses a stored or external language key safely.
         * Unknown, blank, or null values safely default to [SYSTEM].
         */
        fun parse(raw: String?): AppLanguage {
            val normalized = raw?.trim()?.lowercase()?.replace('_', '-') ?: return SYSTEM
            if (normalized.isEmpty()) return SYSTEM
            val primarySubtag = normalized.substringBefore('-')
            return when {
                normalized == "system" || normalized == "system-default" || normalized == "default" -> SYSTEM
                primarySubtag == "en" || normalized == "english" -> ENGLISH
                primarySubtag == "hi" || normalized == "hindi" -> HINDI
                primarySubtag == "gu" || normalized == "gujarati" -> GUJARATI
                else -> SYSTEM
            }
        }

        /**
         * Resolves a phone's system language tag to one of the supported languages.
         * Any unsupported language (or null/blank) falls back to [ENGLISH].
         */
        fun fromSystemLanguageTag(systemLanguageTag: String?): AppLanguage {
            val normalized = systemLanguageTag?.trim()?.lowercase()?.replace('_', '-')
                ?: return ENGLISH
            if (normalized.isEmpty()) return ENGLISH
            return when (normalized.substringBefore('-')) {
                "hi" -> HINDI
                "gu" -> GUJARATI
                "en" -> ENGLISH
                else -> ENGLISH
            }
        }
    }
}
