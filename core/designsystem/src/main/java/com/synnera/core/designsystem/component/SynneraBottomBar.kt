package com.synnera.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.theme.SynneraTheme

/**
 * Pure data model for one tab or centre action item inside [SynneraBottomBar].
 */
data class SynneraBottomBarItem(
    val id: String,
    val label: String,
    @DrawableRes val iconRes: Int,
    val selected: Boolean,
    val isPrimaryAction: Boolean = false,
    val contentDescription: String = label,
    val testTag: String? = null,
    val onClick: () -> Unit,
)

/**
 * Reusable Synnera bottom navigation bar driven purely by plain data and callbacks.
 *
 * Features:
 * - Optional centre primary action item (e.g., "New" order) styled with Synnera brand contrast.
 * - Minimum 48dp touch targets and explicit accessibility semantics (selected, Tab role, contentDescription).
 * - Light & Dark theme safe and resilient to large system font scales.
 * - Properly handles system navigation bar insets.
 */
@Composable
fun SynneraBottomBar(
    items: List<SynneraBottomBarItem>,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = spacing.extraSmall, vertical = spacing.extraSmall),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    SynneraBottomBarCell(
                        item = item,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SynneraBottomBarCell(
    item: SynneraBottomBarItem,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val interactionSource = remember { MutableInteractionSource() }

    val labelColor = when {
        item.selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 60.dp)
            .clip(MaterialTheme.shapes.medium)
            .semantics(mergeDescendants = true) {
                contentDescription = item.contentDescription
                selected = item.selected
                role = Role.Tab
            }
            .then(if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = item.onClick,
            )
            .padding(horizontal = spacing.extraSmall, vertical = spacing.extraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        if (item.isPrimaryAction) {
            Surface(
                shape = CircleShape,
                color = if (item.selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (item.selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                border = BorderStroke(
                    width = if (item.selected) 2.dp else 1.dp,
                    color = if (item.selected) {
                        extendedColors.brandGold
                    } else {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    },
                ),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        } else {
            val pillColor = if (item.selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
            val iconTint = if (item.selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.large)
                    .background(pillColor)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
