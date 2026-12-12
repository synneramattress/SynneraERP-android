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
import androidx.navigation.compose.rememberNavController
import com.synnera.core.designsystem.component.SynneraTextButton
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.R
import com.synnera.party.feature.securitycheck.ui.SecurityCheckRoute
import com.synnera.party.navigation.PartyNavHost

/**
 * Test-flavor signed-in content for Synnera Party.
 *
 * Mounts the verified Party navigation graph and injects the Test-only
 * "Security check (Test only)" button strictly inside the Profile placeholder screen.
 * This file exists strictly inside apps/party/src/envTest and is never compiled into envMain.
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
    val navController = rememberNavController()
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
        PartyNavHost(
            appInfo = appInfo,
            access = access,
            backendProjectId = backendProjectId,
            onSignOutClick = onSignOutClick,
            navController = navController,
            currentLanguage = currentLanguage,
            onLanguageSelected = onLanguageSelected,
            modifier = modifier,
            profileExtraActions = {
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
