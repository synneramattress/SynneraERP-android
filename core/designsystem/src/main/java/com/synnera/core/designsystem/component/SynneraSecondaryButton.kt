package com.synnera.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.theme.SynneraTheme

@Composable
fun SynneraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fullWidth: Boolean = false,
) {
    val spacing = SynneraTheme.spacing
    val isInteractive = enabled && !loading
    val activeContentColor = MaterialTheme.colorScheme.primary
    val borderColor = when {
        isInteractive || loading -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    OutlinedButton(
        onClick = { if (isInteractive) onClick() },
        enabled = isInteractive,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = spacing.large, vertical = spacing.medium),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = activeContentColor,
            disabledContentColor = if (loading) {
                activeContentColor
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
        ),
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = activeContentColor,
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}
