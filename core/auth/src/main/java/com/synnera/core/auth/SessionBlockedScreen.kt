package com.synnera.core.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.UserRole

/**
 * Shared blocked-access screen shown when profile verification fails, account is deactivated,
 * or role does not match the app.
 *
 * - Transient issues (Network / Unknown): offers Retry and Sign out (no confirmation needed).
 * - Access denial (NotProvisioned / UnrecognizedRole / WrongApp / AccountInactive / PermissionDenied):
 *   user is already signed out and offered a button to return to the login screen.
 */
@Composable
fun SessionBlockedScreen(
    appName: String,
    appType: SynneraAppType,
    reason: SessionBlockReason,
    onRetryClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onBackToLoginClick: () -> Unit,
    modifier: Modifier = Modifier,
    blockedRole: UserRole? = null,
) {
    val spacing = SynneraTheme.spacing
    val blockedMessage = resolveSessionBlockedMessage(
        appType = appType,
        reason = reason,
        blockedRole = blockedRole,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.extraLarge)
                .testTag("session_blocked_screen"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("session_blocked_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(MaterialTheme.colorScheme.error),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.extraLarge),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(id = R.string.auth_blocked_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("session_blocked_title"),
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = blockedMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("session_blocked_message"),
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.small),
                    ) {
                        if (reason.allowsRetry) {
                            SynneraPrimaryButton(
                                text = stringResource(id = DesignSystemR.string.action_retry),
                                onClick = onRetryClick,
                                fullWidth = true,
                                modifier = Modifier.testTag("session_blocked_retry_button"),
                            )
                            SynneraSecondaryButton(
                                text = stringResource(id = R.string.auth_action_sign_out),
                                onClick = onSignOutClick,
                                fullWidth = true,
                                modifier = Modifier.testTag("session_blocked_sign_out_button"),
                            )
                        } else {
                            SynneraPrimaryButton(
                                text = stringResource(id = R.string.auth_action_back_to_login),
                                onClick = onBackToLoginClick,
                                fullWidth = true,
                                modifier = Modifier.testTag("session_blocked_back_to_login_button"),
                            )
                        }
                    }
                }
            }
        }
    }
}
