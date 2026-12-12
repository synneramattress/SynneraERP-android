package com.synnera.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R

@Composable
fun SynneraConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = stringResource(id = R.string.action_confirm),
    cancelText: String = stringResource(id = R.string.action_cancel),
    isDangerous: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            if (isDangerous) {
                SynneraDangerButton(
                    text = confirmText,
                    onClick = onConfirm,
                )
            } else {
                SynneraPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                )
            }
        },
        dismissButton = {
            SynneraTextButton(
                text = cancelText,
                onClick = onDismiss,
            )
        },
    )
}
