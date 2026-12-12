package com.synnera.party.feature.securitycheck.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.synnera.core.data.FirestoreSecurityProbeRepository
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraLoadingState
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraScreen
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeExecution
import com.synnera.core.domain.SecurityProbeExpectation
import com.synnera.core.domain.SecurityProbeResult
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.R
import com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckUiState
import com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckViewModel

/**
 * Stateful entry route for the Test-only Security check screen.
 * Exists strictly in apps/party/src/envTest.
 */
@Composable
fun SecurityCheckRoute(
    access: VerifiedSessionAccess,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val repository = remember(context) {
        FirestoreSecurityProbeRepository.create(context.applicationContext)
    }
    val viewModel: SecurityCheckViewModel = viewModel(
        key = "security_check_${access.uid}_${access.role.name}",
        factory = SecurityCheckViewModel.factory(
            uid = access.uid,
            role = access.role,
            repository = repository,
        ),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SecurityCheckScreen(
        uiState = uiState,
        onRunAgainClick = viewModel::runAgain,
        onBackClick = onBackClick,
        modifier = modifier,
    )
}

/**
 * Stateless Test-only Security check UI displaying read-only Firestore rule probe results.
 */
@Composable
fun SecurityCheckScreen(
    uiState: SecurityCheckUiState,
    onRunAgainClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing

    SynneraScreen(
        title = stringResource(id = R.string.party_test_security_check_title),
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        SecurityCheckSummaryCard(uiState = uiState)

        if (uiState.isRunning && uiState.executions.isEmpty()) {
            SynneraCard(modifier = Modifier.testTag("security_check_loading_card")) {
                SynneraLoadingState(
                    message = stringResource(id = R.string.party_test_security_check_running),
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
            ) {
                uiState.executions.forEach { execution ->
                    SecurityProbeCard(execution = execution)
                }
            }
        }

        SynneraPrimaryButton(
            text = stringResource(id = R.string.party_test_security_check_action_run_again),
            onClick = onRunAgainClick,
            loading = uiState.isRunning,
            fullWidth = true,
            modifier = Modifier.testTag("security_check_run_again_button"),
        )
    }
}

@Composable
private fun SecurityCheckSummaryCard(
    uiState: SecurityCheckUiState,
) {
    val spacing = SynneraTheme.spacing

    SynneraCard(modifier = Modifier.testTag("security_check_summary_card")) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SynneraStatusBadge(
                    text = stringResource(id = R.string.party_test_security_check_badge_test_only),
                    type = SynneraStatusType.Info,
                    modifier = Modifier.testTag("security_check_test_only_badge"),
                )

                if (!uiState.isRunning && uiState.executions.isNotEmpty()) {
                    SynneraStatusBadge(
                        text = if (uiState.allPassed) {
                            stringResource(id = R.string.party_test_security_check_status_pass)
                        } else {
                            stringResource(id = R.string.party_test_security_check_status_fail)
                        },
                        type = if (uiState.allPassed) {
                            SynneraStatusType.Success
                        } else {
                            SynneraStatusType.Error
                        },
                        modifier = Modifier.testTag("security_check_summary_badge"),
                    )
                }
            }

            if (uiState.isRunning) {
                Text(
                    text = stringResource(id = R.string.party_test_security_check_running),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("security_check_summary_text"),
                )
            } else if (uiState.executions.isNotEmpty()) {
                val summaryText = when {
                    uiState.allPassed -> stringResource(
                        id = R.string.party_test_security_check_summary_all_passed,
                        uiState.totalCount,
                    )
                    uiState.attentionCount == 1 -> stringResource(
                        id = R.string.party_test_security_check_summary_one_attention,
                    )
                    else -> stringResource(
                        id = R.string.party_test_security_check_summary_many_attention,
                        uiState.attentionCount,
                    )
                }
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("security_check_summary_text"),
                )
            }

            Text(
                text = stringResource(id = R.string.party_test_security_check_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SecurityProbeCard(
    execution: SecurityProbeExecution,
) {
    val spacing = SynneraTheme.spacing
    val (badgeLabelRes, badgeType) = when (execution.result) {
        SecurityProbeResult.PASS ->
            R.string.party_test_security_check_status_pass to SynneraStatusType.Success
        SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED,
        SecurityProbeResult.FAIL_UNEXPECTED_DENIED,
        -> R.string.party_test_security_check_status_fail to SynneraStatusType.Error
        SecurityProbeResult.ERROR_NETWORK,
        SecurityProbeResult.ERROR_OTHER,
        -> R.string.party_test_security_check_status_error to SynneraStatusType.Neutral
    }

    val expectedLabel = when (execution.probe.expected) {
        SecurityProbeExpectation.ALLOWED ->
            stringResource(id = R.string.party_test_security_check_value_allowed)
        SecurityProbeExpectation.DENIED ->
            stringResource(id = R.string.party_test_security_check_value_denied)
    }

    val actualLabel = when (execution.actual) {
        SecurityProbeActual.ALLOWED ->
            stringResource(id = R.string.party_test_security_check_value_allowed)
        SecurityProbeActual.DENIED ->
            stringResource(id = R.string.party_test_security_check_value_denied)
        SecurityProbeActual.NETWORK_ERROR ->
            stringResource(id = R.string.party_test_security_check_value_network_error)
        SecurityProbeActual.OTHER_ERROR ->
            stringResource(id = R.string.party_test_security_check_value_other_error)
    }

    val detailRes = when (execution.result) {
        SecurityProbeResult.PASS -> null
        SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED ->
            R.string.party_test_security_check_detail_unexpected_allowed
        SecurityProbeResult.FAIL_UNEXPECTED_DENIED ->
            R.string.party_test_security_check_detail_unexpected_denied
        SecurityProbeResult.ERROR_NETWORK ->
            R.string.party_test_security_check_detail_network_error
        SecurityProbeResult.ERROR_OTHER ->
            R.string.party_test_security_check_detail_other_error
    }

    SynneraCard(modifier = Modifier.testTag("security_check_probe_${execution.probe.id}")) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
                ) {
                    Text(
                        text = execution.probe.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = execution.probe.pathLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SynneraStatusBadge(
                    text = stringResource(id = badgeLabelRes),
                    type = badgeType,
                    modifier = Modifier.testTag("security_check_badge_${execution.probe.id}"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SynneraKeyValueRow(
                label = stringResource(id = R.string.party_test_security_check_label_expected),
                value = expectedLabel,
                valueTestTag = "security_check_expected_${execution.probe.id}",
            )

            SynneraKeyValueRow(
                label = stringResource(id = R.string.party_test_security_check_label_actual),
                value = actualLabel,
                valueTestTag = "security_check_actual_${execution.probe.id}",
            )

            if (detailRes != null) {
                Text(
                    text = stringResource(id = detailRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (badgeType == SynneraStatusType.Error) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
