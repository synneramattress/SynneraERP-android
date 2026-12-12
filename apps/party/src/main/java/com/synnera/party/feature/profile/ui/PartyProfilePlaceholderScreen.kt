package com.synnera.party.feature.profile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.synnera.core.auth.R as AuthR
import com.synnera.core.auth.SignOutConfirmDialog
import com.synnera.core.auth.toLabelStringRes
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraLanguagePickerDialog
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.component.displayLabel
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.party.R

/**
 * Party Profile placeholder screen holding account details, environment/backend info,
 * the in-app Language setting row, Sign out (with logout confirmation), and optional
 * flavor-specific extra actions.
 */
@Composable
fun PartyProfilePlaceholderScreen(
    appInfo: SynneraAppInfo,
    profile: UserProfile,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    extraActions: (@Composable () -> Unit)? = null,
) {
    val spacing = SynneraTheme.spacing
    var showSignOutConfirmation by rememberSaveable { mutableStateOf(false) }
    var showLanguagePicker by rememberSaveable { mutableStateOf(false) }

    val environmentLabel = when (appInfo.environment) {
        SynneraEnvironment.TEST -> stringResource(id = DesignSystemR.string.environment_test)
        SynneraEnvironment.MAIN -> stringResource(id = DesignSystemR.string.environment_main)
    }
    val displayIdentity = profile.name?.takeIf { it.isNotBlank() }
        ?: profile.email?.takeIf { it.isNotBlank() }
        ?: stringResource(id = AuthR.string.auth_signed_in_unavailable)
    val roleLabel = stringResource(id = profile.role.toLabelStringRes())
    val languageLabel = currentLanguage.displayLabel()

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

    if (showLanguagePicker) {
        SynneraLanguagePickerDialog(
            selectedLanguage = currentLanguage,
            onSelectLanguage = onLanguageSelected,
            onDismiss = { showLanguagePicker = false },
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .testTag("party_profile_language_row")
                        .clickable { showLanguagePicker = true }
                        .padding(vertical = spacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_synnera_language),
                        contentDescription = stringResource(id = DesignSystemR.string.cd_change_language),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(id = DesignSystemR.string.label_language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(0.45f),
                    )
                    Text(
                        text = languageLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .weight(0.55f)
                            .testTag("party_profile_language_value"),
                    )
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_synnera_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }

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
