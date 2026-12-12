package com.synnera.party.feature.profile.ui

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
import com.synnera.core.auth.R as AuthR
import com.synnera.core.auth.SignOutConfirmDialog
import com.synnera.core.auth.toLabelStringRes
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.party.R

/**
 * Party Profile placeholder screen holding account details, environment/backend info,
 * the Sign out button (with logout confirmation), and optional flavor-specific extra actions.
 */
@Composable
fun PartyProfilePlaceholderScreen(
    appInfo: SynneraAppInfo,
    profile: UserProfile,
    backendProjectId: String?,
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
        ?: stringResource(id = AuthR.string.auth_signed_in_unavailable)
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("party_profile_screen"),
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
        SynneraCard(modifier = Modifier.testTag("party_profile_account_card")) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                Text(
                    text = stringResource(id = R.string.party_nav_profile),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraKeyValueRow(
                    label = stringResource(id = AuthR.string.auth_signed_in_account_label),
                    value = displayIdentity,
                    valueTestTag = "party_profile_identity",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = AuthR.string.auth_signed_in_role_label),
                    value = roleLabel,
                    valueTestTag = "party_profile_role",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_environment),
                    value = environmentLabel,
                    valueTestTag = "party_profile_environment",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_backend_project),
                    value = backendProjectId?.takeIf { it.isNotBlank() }
                        ?: stringResource(id = DesignSystemR.string.backend_not_connected),
                    valueTestTag = "party_profile_backend_project",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraSecondaryButton(
                    text = stringResource(id = AuthR.string.auth_action_sign_out),
                    onClick = { showSignOutConfirmation = true },
                    fullWidth = true,
                    modifier = Modifier.testTag("party_profile_sign_out_button"),
                )

                extraActions?.invoke()
            }
        }

        SynneraPlaceholderDestination(
            title = stringResource(id = R.string.party_nav_profile),
            partReference = stringResource(id = R.string.party_placeholder_ref_profile),
        )
    }
}
