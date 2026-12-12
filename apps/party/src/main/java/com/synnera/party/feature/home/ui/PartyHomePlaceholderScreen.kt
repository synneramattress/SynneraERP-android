package com.synnera.party.feature.home.ui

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
import com.synnera.core.auth.R as AuthR
import com.synnera.core.auth.toLabelStringRes
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.UserProfile
import com.synnera.party.R

/**
 * Party Home placeholder preserving the signed-in welcome details (name or email, role "Party")
 * until the real Party dashboard is built in a later phase.
 */
@Composable
fun PartyHomePlaceholderScreen(
    profile: UserProfile,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val displayIdentity = profile.name?.takeIf { it.isNotBlank() }
        ?: profile.email?.takeIf { it.isNotBlank() }
        ?: stringResource(id = AuthR.string.auth_signed_in_unavailable)
    val roleLabel = stringResource(id = profile.role.toLabelStringRes())

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("party_home_screen"),
        verticalArrangement = Arrangement.spacedBy(spacing.large),
    ) {
        SynneraCard(modifier = Modifier.testTag("party_home_welcome_card")) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                SynneraStatusBadge(
                    text = stringResource(id = AuthR.string.auth_signed_in_title),
                    type = SynneraStatusType.Success,
                    modifier = Modifier.testTag("party_home_signed_in_badge"),
                )

                Text(
                    text = stringResource(id = R.string.party_home_welcome_title, displayIdentity),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("party_home_welcome_heading"),
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraKeyValueRow(
                    label = stringResource(id = AuthR.string.auth_signed_in_account_label),
                    value = displayIdentity,
                    valueTestTag = "party_home_identity",
                )

                SynneraKeyValueRow(
                    label = stringResource(id = AuthR.string.auth_signed_in_role_label),
                    value = roleLabel,
                    valueTestTag = "party_home_role",
                )
            }
        }

        SynneraPlaceholderDestination(
            title = stringResource(id = R.string.party_nav_home),
            partReference = stringResource(id = R.string.party_placeholder_ref_dashboard),
        )
    }
}
