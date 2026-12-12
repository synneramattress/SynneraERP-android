package com.synnera.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraConfirmDialog
import com.synnera.core.designsystem.component.SynneraConfirmDialogStyle

/**
 * Reusable sign-out confirmation dialog shared across all four Synnera apps.
 *
 * Wraps the existing SynneraConfirmDialog from :core:designsystem with Destructive styling.
 */
@Composable
fun SignOutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    SynneraConfirmDialog(
        title = stringResource(id = R.string.auth_sign_out_confirm_title),
        message = stringResource(id = R.string.auth_sign_out_confirm_message),
        confirmText = stringResource(id = R.string.auth_action_sign_out),
        cancelText = stringResource(id = DesignSystemR.string.action_cancel),
        style = SynneraConfirmDialogStyle.Destructive,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}
