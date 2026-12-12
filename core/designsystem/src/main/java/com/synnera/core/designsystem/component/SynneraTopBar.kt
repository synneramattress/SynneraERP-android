package com.synnera.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R

/**
 * Pure data model for an action icon in [SynneraTopBar].
 *
 * Badge-ready ([showBadge] / [badgeCount]) without binding to any navigation or data layer.
 */
data class SynneraTopBarAction(
    val id: String,
    @DrawableRes val iconRes: Int,
    val contentDescription: String,
    val showBadge: Boolean = false,
    val badgeCount: Int? = null,
    val testTag: String? = null,
    val onClick: () -> Unit,
)

/**
 * Reusable Synnera top app bar driven purely by plain data and callbacks.
 *
 * Supports an optional back button and badge-ready action icons (e.g., Notifications bell, Profile).
 * Enforces >= 48dp touch targets and Light/Dark theme safety.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SynneraTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    actions: List<SynneraTopBarAction> = emptyList(),
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("synnera_top_bar_back"),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_synnera_arrow_back),
                        contentDescription = stringResource(id = R.string.action_back),
                    )
                }
            }
        },
        actions = {
            actions.forEach { action ->
                IconButton(
                    onClick = action.onClick,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .then(if (action.testTag != null) Modifier.testTag(action.testTag) else Modifier),
                ) {
                    if (action.showBadge || (action.badgeCount != null && action.badgeCount > 0)) {
                        BadgedBox(
                            badge = {
                                val count = action.badgeCount
                                if (count != null && count > 0) {
                                    Badge {
                                        Text(
                                            text = if (count > 99) "99+" else count.toString(),
                                            maxLines = 1,
                                        )
                                    }
                                } else {
                                    Badge()
                                }
                            },
                        ) {
                            Icon(
                                painter = painterResource(id = action.iconRes),
                                contentDescription = action.contentDescription,
                            )
                        }
                    } else {
                        Icon(
                            painter = painterResource(id = action.iconRes),
                            contentDescription = action.contentDescription,
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}
