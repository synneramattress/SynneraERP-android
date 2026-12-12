package com.synnera.party.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.synnera.core.auth.LoginScreen
import com.synnera.core.auth.LoginUiState
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment

/**
 * Decides whether Synnera Party shows the shared LoginScreen or the temporary Signed-in screen.
 */
@Composable
fun PartyAuthRoot(
    appInfo: SynneraAppInfo,
    backendProjectId: String?,
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val signedInUser = uiState.signedInUser
    if (signedInUser != null) {
        PartySignedInScreen(
            appInfo = appInfo,
            user = signedInUser,
            backendProjectId = backendProjectId,
            onSignOutClick = onSignOutClick,
            modifier = modifier,
        )
    } else {
        val environmentBadge = if (appInfo.environment == SynneraEnvironment.TEST) {
            stringResource(id = DesignSystemR.string.environment_test)
        } else {
            null
        }
        LoginScreen(
            appName = appInfo.appName,
            environmentLabel = environmentBadge,
            uiState = uiState,
            onEmailChange = onEmailChange,
            onPasswordChange = onPasswordChange,
            onLoginClick = onLoginClick,
            onForgotPasswordClick = onForgotPasswordClick,
            modifier = modifier,
        )
    }
}
