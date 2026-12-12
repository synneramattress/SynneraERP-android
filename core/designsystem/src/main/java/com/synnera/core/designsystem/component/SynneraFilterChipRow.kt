package com.synnera.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R
import com.synnera.core.designsystem.theme.SynneraTheme

/**
 * Plain data item for [SynneraFilterChipRow].
 */
data class SynneraFilterOption(
    val id: String,
    val label: String,
    val testTag: String? = null,
)

/**
 * Scrollable single-select filter chip row with >= 48dp touch targets and Light/Dark/large-font safety.
 */
@Composable
fun SynneraFilterChipRow(
    options: List<SynneraFilterOption>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    SynneraFilterChipRow(
        options = options,
        selectedIds = if (selectedId != null) setOf(selectedId) else emptySet(),
        onToggle = onSelect,
        modifier = modifier,
        contentPadding = contentPadding,
    )
}

/**
 * Scrollable multi-select filter chip row with >= 48dp touch targets and Light/Dark/large-font safety.
 */
@Composable
fun SynneraFilterChipRow(
    options: List<SynneraFilterOption>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val spacing = SynneraTheme.spacing

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        items(items = options, key = { it.id }) { option ->
            val isSelected = option.id in selectedIds
            FilterChip(
                selected = isSelected,
                onClick = { onToggle(option.id) },
                label = {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                leadingIcon = if (isSelected) {
                    {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_synnera_check),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    null
                },
                shape = MaterialTheme.shapes.medium,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .then(
                        if (option.testTag != null) {
                            Modifier.testTag(option.testTag)
                        } else {
                            Modifier.testTag("synnera_filter_chip_${option.id}")
                        },
                    ),
            )
        }
    }
}
