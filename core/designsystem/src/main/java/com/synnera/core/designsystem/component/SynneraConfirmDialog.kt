package com.synnera.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R

/**
 * Visual emphasis style for [SynneraConfirmDialog].
 *
 * Usage rule (shared by all four Synnera apps):
 * Any delete, cancel-order, deactivate, or sign-out action MUST prompt the user through
 * [SynneraConfirmDialog] using [Destructive] styling (danger colours) before proceeding.
 */
enum class SynneraConfirmDialogStyle {
    Standard,
    Destructive,
}

@Composable
fun SynneraConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = stringResource(id = R.string.action_confirm),
    cancelText: String = stringResource(id = R.string.action_cancel),
    isDangerous: Boolean = false,
    style: SynneraConfirmDialogStyle = if (isDangerous) {
        SynneraConfirmDialogStyle.Destructive
    } else {
        SynneraConfirmDialogStyle.Standard
    },
    modifier: Modifier = Modifier,
) {
    val isDestructive = isDangerous || style == SynneraConfirmDialogStyle.Destructive
    val titleColor = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("synnera_confirm_dialog"),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = titleColor,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = titleColor,
                modifier = Modifier.testTag("synnera_confirm_dialog_title"),
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            if (isDestructive) {
                SynneraDangerButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.testTag("synnera_confirm_dialog_confirm_destructive"),
                )
            } else {
                SynneraPrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    modifier = Modifier.testTag("synnera_confirm_dialog_confirm"),
                )
            }
        },
        dismissButton = {
            SynneraTextButton(
                text = cancelText,
                onClick = onDismiss,
                modifier = Modifier.testTag("synnera_confirm_dialog_cancel"),
            )
        },
    )
}
