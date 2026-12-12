package com.synnera.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.synnera.core.designsystem.theme.SynneraTheme

enum class SynneraStatusType {
    Success,
    Warning,
    Info,
    Error,
    Neutral,
    Gold,
}

@Composable
fun SynneraStatusBadge(
    text: String,
    type: SynneraStatusType,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val colorScheme = MaterialTheme.colorScheme

    val (containerColor, contentColor) = when (type) {
        SynneraStatusType.Success -> extendedColors.successContainer to extendedColors.onSuccessContainer
        SynneraStatusType.Warning -> extendedColors.warningContainer to extendedColors.onWarningContainer
        SynneraStatusType.Info -> extendedColors.infoContainer to extendedColors.onInfoContainer
        SynneraStatusType.Error -> colorScheme.errorContainer to colorScheme.onErrorContainer
        SynneraStatusType.Neutral -> colorScheme.surfaceVariant to colorScheme.onSurfaceVariant
        SynneraStatusType.Gold -> extendedColors.brandGold to extendedColors.onBrandGold
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small),
        )
    }
}
