package com.synnera.party.feature.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.party.R

/**
 * Temporary minimal screen shown after a successful Firebase Auth sign-in in Part 2.2.
 *
 * Role verification and Party home screens are added in subsequent parts.
 */
@Composable
fun PartySignedInScreen(
    appInfo: SynneraAppInfo,
    user: AuthUser,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val environmentLabel = when (appInfo.environment) {
        SynneraEnvironment.TEST -> stringResource(id = DesignSystemR.string.environment_test)
        SynneraEnvironment.MAIN -> stringResource(id = DesignSystemR.string.environment_main)
    }

    SynneraScreen(
        title = appInfo.appName,
        modifier = modifier,
    ) {
        SynneraCard(modifier = Modifier.testTag("party_signed_in_card")) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                SynneraStatusBadge(
                    text = stringResource(id = R.string.party_signed_in_title),
                    type = SynneraStatusType.Success,
                    modifier = Modifier.testTag("party_signed_in_badge"),
                )

                Text(
                    text = stringResource(id = R.string.party_signed_in_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("party_signed_in_heading"),
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraKeyValueRow(
                    label = stringResource(id = R.string.party_signed_in_email_label),
                    value = user.email?.takeIf { it.isNotBlank() }
                        ?: stringResource(id = R.string.party_signed_in_email_unavailable),
                    valueTestTag = "party_signed_in_email",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_environment),
                    value = environmentLabel,
                    valueTestTag = "party_signed_in_environment",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = DesignSystemR.string.label_backend_project),
                    value = backendProjectId?.takeIf { it.isNotBlank() }
                        ?: stringResource(id = DesignSystemR.string.backend_not_connected),
                    valueTestTag = "party_signed_in_backend_project",
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = stringResource(id = R.string.party_signed_in_role_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("party_signed_in_role_note"),
                )

                SynneraSecondaryButton(
                    text = stringResource(id = R.string.party_action_sign_out),
                    onClick = onSignOutClick,
                    fullWidth = true,
                    modifier = Modifier.testTag("party_sign_out_button"),
                )
            }
        }
    }
}
