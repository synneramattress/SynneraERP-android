package com.synnera.core.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraScreen
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile

/**
 * Reusable temporary signed-in summary screen shared across Synnera apps until dashboards arrive.
 *
 * Displays "Signed in", the person's name (or email if name is absent), their friendly role label,
 * environment/backend info, a note, and a Sign out button with confirmation dialog.
 */
@Composable
fun SignedInAccountScreen(
    appInfo: SynneraAppInfo,
    profile: UserProfile,
    backendProjectId: String?,
    noteText: String,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    extraActions: (@Composable () -> Unit)? = null,
) {
    val spacing = SynneraTheme.spacing
    var showSignOutConfirmation by rememberSaveable { mutableStateOf(false) }

    val environmentLabel = when (appInfo.environment) {
        SynneraEnvironment.TEST -> stringResource(id = DesignSystemR.string.environment_test)
        SynneraEnvironment.MAIN -> stringResource(id = DesignSystemR.string.environment_main)
    }
    val displayIdentity = profile.name?.takeIf { it.isNotBlank() }
        ?: profile.email?.takeIf { it.isNotBlank() }
        ?: stringResource(id = R.string.auth_signed_in_unavailable)
    val roleLabel = stringResource(id = profile.role.toLabelStringRes())

    if (showSignOutConfirmation) {
        SignOutConfirmDialog(
            onConfirm = {
                showSignOutConfirmation = false
                onSignOutClick()
            },
            onDismiss = {
                showSignOutConfirmation = false
            },
        )
    }

    SynneraScreen(
        title = appInfo.appName,
        modifier = modifier,
    ) {
        SynneraCard(modifier = Modifier.testTag("signed_in_account_card")) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                SynneraStatusBadge(
                    text = stringResource(id = R.string.auth_signed_in_title),
                    type = SynneraStatusType.Success,
                    modifier = Modifier.testTag("signed_in_badge"),
                )

                Text(
                    text = stringResource(id = R.string.auth_signed_in_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("signed_in_heading"),
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraKeyValueRow(
                    label = stringResource(id = R.string.auth_signed_in_account_label),
                    value = displayIdentity,
                    valueTestTag = "signed_in_identity",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = R.string.auth_signed_in_role_label),
                    value = roleLabel,
                    valueTestTag = "signed_in_role",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_environment),
                    value = environmentLabel,
                    valueTestTag = "signed_in_environment",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_backend_project),
                    value = backendProjectId?.takeIf { it.isNotBlank() }
                        ?: stringResource(id = DesignSystemR.string.backend_not_connected),
                    valueTestTag = "signed_in_backend_project",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = noteText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("signed_in_note"),
                )

                SynneraSecondaryButton(
                    text = stringResource(id = R.string.auth_action_sign_out),
                    onClick = { showSignOutConfirmation = true },
                    fullWidth = true,
                    modifier = Modifier.testTag("signed_in_sign_out_button"),
                )

                extraActions?.invoke()
            }
        }
    }
}
