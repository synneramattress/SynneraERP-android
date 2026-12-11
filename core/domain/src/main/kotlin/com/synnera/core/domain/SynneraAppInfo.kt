package com.synnera.core.domain

/**
 * Build environment matching Synnera's two Firebase projects (Test and Main).
 */
enum class SynneraEnvironment {
    TEST,
    MAIN;

    companion object {
        fun fromKey(key: String): SynneraEnvironment =
            if (key.equals("test", ignoreCase = true)) TEST else MAIN
    }
}

/**
 * Shared metadata passed from each application's MainActivity into the foundation screen.
 */
data class SynneraAppInfo(
    val appName: String,
    val applicationId: String,
    val environment: SynneraEnvironment,
    val versionName: String,
    val versionCode: Int,
)

/**
 * Shared formatting utility for displaying app version details consistently across all four apps.
 */
object SynneraVersionFormatter {
    fun formatVersionSummary(versionName: String, versionCode: Int): String =
        "v$versionName ($versionCode)"
}
