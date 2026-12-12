package com.synnera.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.synnera.core.designsystem.R
import com.synnera.core.domain.SynneraResult

@Composable
fun <T> SynneraResultContent(
    result: SynneraResult<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    loadingMessage: String = stringResource(id = R.string.state_loading),
    retryLabel: String = stringResource(id = R.string.action_retry),
    content: @Composable (T) -> Unit,
) {
    when (result) {
        is SynneraResult.Loading -> {
            SynneraLoadingState(
                modifier = modifier,
                message = loadingMessage,
            )
        }
        is SynneraResult.Error -> {
            val fallbackMessage = stringResource(id = R.string.state_error_generic)
            SynneraErrorState(
                message = result.message?.takeIf { it.isNotBlank() } ?: fallbackMessage,
                onRetry = onRetry,
                modifier = modifier,
                retryLabel = retryLabel,
            )
        }
        is SynneraResult.Success -> {
            content(result.data)
        }
    }
}
