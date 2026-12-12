package com.synnera.party.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.VerifiedSessionAccess

/**
 * Main-flavor signed-in content for Synnera Party.
 * Contains only the verified signed-in screen (no Test-only tools or buttons).
 */
@Composable
internal fun PartyReadyContent(
    appInfo: SynneraAppInfo,
    access: VerifiedSessionAccess,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PartySignedInScreen(
        appInfo = appInfo,
        profile = access.profile,
        backendProjectId = backendProjectId,
        onSignOutClick = onSignOutClick,
        modifier = modifier,
    )
}
