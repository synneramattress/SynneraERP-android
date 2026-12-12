package com.synnera.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.synnera.core.common.SynneraLocaleHelper
import com.synnera.core.domain.AppLanguage

val LocalSynneraAppLanguage = staticCompositionLocalOf { AppLanguage.SYSTEM }

/**
 * Provides a localized [LocalContext] and [LocalConfiguration] for the entire Compose subtree
 * so changing [language] re-draws every visible string (screens, top bar, bottom bar, dialogs)
 * immediately without restarting the Activity or losing navigation/session state.
 *
 * Preserves Light/Dark `uiMode`, orientation, screen dimensions, and font scale from the host
 * [LocalConfiguration].
 */
@Composable
fun SynneraLocalizedContent(
    language: AppLanguage,
    systemLanguageTag: String? = null,
    content: @Composable () -> Unit,
) {
    val baseContext = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val resolvedSystemTag = systemLanguageTag ?: SynneraLocaleHelper.currentSystemLanguageTag()

    val localizedContext = remember(baseContext, baseConfiguration, language, resolvedSystemTag) {
        SynneraLocaleHelper.createLocalizedContext(
            baseContext = baseContext,
            language = language,
            baseConfiguration = baseConfiguration,
            systemLanguageTag = resolvedSystemTag,
        )
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalSynneraAppLanguage provides language,
        content = content,
    )
}
