package com.synnera.party.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.synnera.core.auth.SignedInAccountScreen
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.UserProfile
import com.synnera.party.R

/**
 * Temporary minimal screen shown after a verified Party profile passes the role gate in Part 2.3.
 */
@Composable
fun PartySignedInScreen(
    appInfo: SynneraAppInfo,
    profile: UserProfile,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraActions: (@Composable () -> Unit)? = null,
) {
    SignedInAccountScreen(
        appInfo = appInfo,
        profile = profile,
        backendProjectId = backendProjectId,
        noteText = stringResource(id = R.string.party_signed_in_dashboard_note),
        onSignOutClick = onSignOutClick,
        modifier = modifier,
        extraActions = extraActions,
    )
}
