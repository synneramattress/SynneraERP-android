package com.synnera.party.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.navigation.PartyNavHost

/**
 * Main-flavor signed-in content for Synnera Party.
 * Hosts only the verified Party navigation graph (no Test-only tools or buttons).
 */
@Composable
internal fun PartyReadyContent(
    appInfo: SynneraAppInfo,
    access: VerifiedSessionAccess,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
) {
    PartyNavHost(
        appInfo = appInfo,
        access = access,
        backendProjectId = backendProjectId,
        onSignOutClick = onSignOutClick,
        currentLanguage = currentLanguage,
        onLanguageSelected = onLanguageSelected,
        modifier = modifier,
    )
}
