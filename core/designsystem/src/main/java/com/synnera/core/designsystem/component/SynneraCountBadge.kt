package com.synnera.core.designsystem.component

import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.synnera.core.designsystem.R

/**
 * Pure count formatting for [SynneraCountBadge]:
 * returns null at 0 or negative (hidden), "1".."99", or "99+" above 99.
 */
fun formatSynneraBadgeCount(count: Int): String? = when {
    count <= 0 -> null
    count > 99 -> "99+"
    else -> count.toString()
}

/**
 * Reusable numeric count badge shared by all four Synnera apps.
 *
 * - Hidden completely when [count] <= 0
 * - Displays Latin digits 1..99, then "99+"
 * - Provides an accessible content description
 */
@Composable
fun SynneraCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    if (count <= 0) return

    val displayText = if (count > 99) {
        stringResource(id = R.string.badge_count_overflow)
    } else {
        count.toString()
    }
    val resolvedDescription = contentDescription
        ?: stringResource(id = R.string.cd_badge_count, displayText)

    Badge(
        modifier = modifier.semantics {
            this.contentDescription = resolvedDescription
        },
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError,
    ) {
        Text(
            text = displayText,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}
