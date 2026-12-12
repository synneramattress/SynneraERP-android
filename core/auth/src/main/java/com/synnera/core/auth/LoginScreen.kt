package com.synnera.core.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.component.SynneraTextButton
import com.synnera.core.designsystem.component.SynneraTextField
import com.synnera.core.designsystem.theme.SynneraTheme

/**
 * Reusable Synnera email/password login screen shared by all four apps.
 *
 * Supports Light/Dark themes, large font scaling, keyboard-safe scrolling, autofill hints,
 * and localised English/Hindi/Gujarati messaging.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LoginScreen(
    appName: String,
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    modifier: Modifier = Modifier,
    environmentLabel: String? = null,
    currentLanguageLabel: String? = null,
    onLanguageClick: (() -> Unit)? = null,
) {
    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.extraLarge),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("login_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(extendedColors.brandGold),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.extraLarge),
                    verticalArrangement = Arrangement.spacedBy(spacing.large),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("login_app_name"),
                        )
                        Text(
                            text = stringResource(id = DesignSystemR.string.brand_tagline),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("login_brand_tagline"),
                        )
                        if (!environmentLabel.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(spacing.extraSmall))
                            SynneraStatusBadge(
                                text = environmentLabel,
                                type = SynneraStatusType.Gold,
                                modifier = Modifier.testTag("login_environment_badge"),
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                        Text(
                            text = stringResource(id = R.string.auth_title_sign_in),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(id = R.string.auth_subtitle_sign_in),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (uiState.errorMessage != null) {
                        LoginFeedbackBanner(
                            message = stringResource(id = uiState.errorMessage.toStringRes()),
                            isError = true,
                            modifier = Modifier.testTag("login_error_banner"),
                        )
                    } else if (uiState.infoMessage != null) {
                        LoginFeedbackBanner(
                            message = stringResource(id = uiState.infoMessage.toStringRes()),
                            isError = false,
                            modifier = Modifier.testTag("login_info_banner"),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                        SynneraTextField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            label = stringResource(id = R.string.auth_label_email),
                            hint = stringResource(id = R.string.auth_hint_email),
                            errorText = uiState.emailError?.let { stringResource(id = it.toStringRes()) },
                            enabled = !uiState.isBusy,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                            ),
                            modifier = Modifier
                                .synneraAutofill(
                                    autofillTypes = listOf(
                                        AutofillType.EmailAddress,
                                        AutofillType.Username,
                                    ),
                                    onFill = onEmailChange,
                                )
                                .testTag("login_email_field"),
                        )

                        SynneraTextField(
                            value = uiState.password,
                            onValueChange = onPasswordChange,
                            label = stringResource(id = R.string.auth_label_password),
                            errorText = uiState.passwordError?.let { stringResource(id = it.toStringRes()) },
                            enabled = !uiState.isBusy,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    onLoginClick()
                                },
                            ),
                            isPassword = true,
                            passwordToggleTestTag = "login_password_toggle",
                            modifier = Modifier
                                .synneraAutofill(
                                    autofillTypes = listOf(AutofillType.Password),
                                    onFill = onPasswordChange,
                                )
                                .testTag("login_password_field"),
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.small),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        SynneraPrimaryButton(
                            text = stringResource(id = R.string.auth_action_login),
                            onClick = {
                                focusManager.clearFocus()
                                onLoginClick()
                            },
                            enabled = !uiState.isBusy,
                            loading = uiState.isLoading,
                            fullWidth = true,
                            modifier = Modifier.testTag("login_submit_button"),
                        )

                        SynneraTextButton(
                            text = stringResource(id = R.string.auth_action_forgot_password),
                            onClick = {
                                focusManager.clearFocus()
                                onForgotPasswordClick()
                            },
                            enabled = !uiState.isBusy,
                            loading = uiState.isSendingReset,
                            modifier = Modifier.testTag("login_forgot_password_button"),
                        )
                    }
                }
            }

            if (onLanguageClick != null) {
                Spacer(modifier = Modifier.height(spacing.medium))
                TextButton(
                    onClick = {
                        focusManager.clearFocus()
                        onLanguageClick()
                    },
                    enabled = !uiState.isBusy,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("login_language_button"),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = DesignSystemR.drawable.ic_synnera_language),
                            contentDescription = stringResource(id = DesignSystemR.string.cd_change_language),
                            modifier = Modifier.size(20.dp),
                        )
                        val languageText = if (!currentLanguageLabel.isNullOrBlank()) {
                            stringResource(
                                id = R.string.auth_action_language_with_current,
                                stringResource(id = DesignSystemR.string.label_language),
                                currentLanguageLabel,
                            )
                        } else {
                            stringResource(id = DesignSystemR.string.label_language)
                        }
                        Text(
                            text = languageText,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginFeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val containerColor = if (isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        extendedColors.successContainer
    }
    val contentColor = if (isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        extendedColors.onSuccessContainer
    }
    val borderColor = if (isError) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
    } else {
        extendedColors.success.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = contentColor,
            modifier = Modifier.padding(spacing.medium),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
private fun Modifier.synneraAutofill(
    autofillTypes: List<AutofillType>,
    onFill: (String) -> Unit,
): Modifier = composed {
    val autofill = LocalAutofill.current
    val autofillTree = LocalAutofillTree.current
    val autofillNode = remember(autofillTypes) {
        AutofillNode(
            autofillTypes = autofillTypes,
            onFill = onFill,
        )
    }
    DisposableEffect(autofillNode, autofillTree) {
        autofillTree += autofillNode
        onDispose { }
    }
    this
        .onGloballyPositioned { coordinates ->
            autofillNode.boundingBox = coordinates.boundsInWindow()
        }
        .onFocusChanged { focusState ->
            if (focusState.isFocused) {
                autofill?.requestAutofillForNode(autofillNode)
            } else {
                autofill?.cancelAutofillForNode(autofillNode)
            }
        }
}
