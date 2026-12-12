package com.synnera.party.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.synnera.core.auth.LoginScreen
import com.synnera.core.auth.LoginUiState
import com.synnera.core.auth.SessionBlockedScreen
import com.synnera.core.auth.SessionLoadingScreen
import com.synnera.core.auth.SessionUiState
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraLanguagePickerDialog
import com.synnera.core.designsystem.component.displayLabel
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment

/**
 * Top-level session router for Synnera Party:
 * Loading -> SignedOut (Login) -> Ready (verified Party profile) or Blocked.
 */
@Composable
fun PartyAuthRoot(
    appInfo: SynneraAppInfo,
    backendProjectId: String?,
    sessionState: SessionUiState,
    loginUiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRetrySessionClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
) {
    when (sessionState) {
        SessionUiState.Loading -> {
            SessionLoadingScreen(modifier = modifier)
        }

        SessionUiState.SignedOut -> {
            var showLanguagePicker by rememberSaveable { mutableStateOf(false) }
            val environmentBadge = if (appInfo.environment == SynneraEnvironment.TEST) {
                stringResource(id = DesignSystemR.string.environment_test)
            } else {
                null
            }

            if (showLanguagePicker) {
                SynneraLanguagePickerDialog(
                    selectedLanguage = currentLanguage,
                    onSelectLanguage = onLanguageSelected,
                    onDismiss = { showLanguagePicker = false },
                )
            }

            LoginScreen(
                appName = appInfo.appName,
                environmentLabel = environmentBadge,
                uiState = loginUiState,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onLoginClick = onLoginClick,
                onForgotPasswordClick = onForgotPasswordClick,
                currentLanguageLabel = currentLanguage.displayLabel(),
                onLanguageClick = { showLanguagePicker = true },
                modifier = modifier,
            )
        }

        is SessionUiState.Ready -> {
            key(sessionState.access.uid) {
                PartyReadyContent(
                    appInfo = appInfo,
                    access = sessionState.access,
                    backendProjectId = backendProjectId,
                    onSignOutClick = onSignOutClick,
                    currentLanguage = currentLanguage,
                    onLanguageSelected = onLanguageSelected,
                    modifier = modifier,
                )
            }
        }

        is SessionUiState.Blocked -> {
            SessionBlockedScreen(
                appName = appInfo.appName,
                appType = SynneraAppType.PARTY,
                reason = sessionState.reason,
                blockedRole = sessionState.blockedRole,
                onRetryClick = onRetrySessionClick,
                onSignOutClick = onSignOutClick,
                onBackToLoginClick = onBackToLoginClick,
                modifier = modifier,
            )
        }
    }
}
