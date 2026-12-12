package com.synnera.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R
import com.synnera.core.designsystem.theme.SynneraTheme

/**
 * Reusable placeholder destination card shown for navigation screens whose full business
 * features arrive in later phases.
 *
 * Reuses [SynneraCard], [SynneraStatusBadge], and Synnera spacing/typography tokens.
 */
@Composable
fun SynneraPlaceholderDestination(
    title: String,
    modifier: Modifier = Modifier,
    partReference: String? = null,
    bodyContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val spacing = SynneraTheme.spacing

    SynneraCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("synnera_placeholder_destination"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SynneraStatusBadge(
                    text = stringResource(id = R.string.placeholder_badge_coming_soon),
                    type = SynneraStatusType.Info,
                )
                if (!partReference.isNullOrBlank()) {
                    SynneraStatusBadge(
                        text = partReference,
                        type = SynneraStatusType.Neutral,
                        modifier = Modifier.testTag("synnera_placeholder_part_reference"),
                    )
                }
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("synnera_placeholder_title"),
            )

            Text(
                text = stringResource(id = R.string.placeholder_comes_in_later_part),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("synnera_placeholder_message"),
            )

            if (bodyContent != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                bodyContent()
            }
        }
    }
}
