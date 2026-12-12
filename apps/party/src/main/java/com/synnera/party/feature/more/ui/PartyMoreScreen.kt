package com.synnera.party.feature.more.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraSectionHeader
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.party.R
import com.synnera.party.navigation.PartyDestination

/**
 * Simple "More" list screen for Synnera Party opening Rates, Brochure, Announcements, and Profile.
 */
@Composable
fun PartyMoreScreen(
    onDestinationClick: (PartyDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("party_more_screen"),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        SynneraSectionHeader(
            title = stringResource(id = R.string.party_more_section_title),
        )

        PartyDestination.moreMenuDestinations.forEach { destination ->
            val label = stringResource(id = destination.labelRes)
            SynneraCard(
                onClick = { onDestinationClick(destination) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .testTag("party_more_item_${destination.route}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(id = destination.iconRes),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = painterResource(id = DesignSystemR.drawable.ic_synnera_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
