package com.synnera.party.feature.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.component.SynneraTextButton
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.R
import com.synnera.party.feature.securitycheck.ui.SecurityCheckRoute

/**
 * Test-flavor signed-in content for Synnera Party.
 *
 * Adds the Test-only "Security check (Test only)" entry button and screen.
 * This file exists strictly inside apps/party/src/envTest and is never compiled into envMain.
 */
@Composable
internal fun PartyReadyContent(
    appInfo: SynneraAppInfo,
    access: VerifiedSessionAccess,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSecurityCheck by rememberSaveable { mutableStateOf(false) }

    if (showSecurityCheck) {
        BackHandler {
            showSecurityCheck = false
        }
        SecurityCheckRoute(
            access = access,
            onBackClick = { showSecurityCheck = false },
            modifier = modifier,
        )
    } else {
        PartySignedInScreen(
            appInfo = appInfo,
            profile = access.profile,
            backendProjectId = backendProjectId,
            onSignOutClick = onSignOutClick,
            modifier = modifier,
            extraActions = {
                SynneraTextButton(
                    text = stringResource(id = R.string.party_test_security_check_entry),
                    onClick = { showSecurityCheck = true },
                    fullWidth = true,
                    modifier = Modifier.testTag("party_security_check_entry_button"),
                )
            },
        )
    }
}
