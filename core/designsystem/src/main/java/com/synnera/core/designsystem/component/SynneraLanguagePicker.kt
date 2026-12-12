package com.synnera.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.R
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AppLanguage

/**
 * Returns the user-facing display label for an [AppLanguage].
 *
 * Each concrete language is always shown in its own native script so users can find
 * their language regardless of the currently active app language.
 */
@Composable
fun AppLanguage.displayLabel(): String = when (this) {
    AppLanguage.SYSTEM -> stringResource(id = R.string.language_option_system)
    AppLanguage.ENGLISH -> stringResource(id = R.string.language_option_english)
    AppLanguage.HINDI -> stringResource(id = R.string.language_option_hindi)
    AppLanguage.GUJARATI -> stringResource(id = R.string.language_option_gujarati)
}

/**
 * Reusable in-app language selector dialog shared by all four Synnera apps.
 *
 * Displays all four choices ("System default", "English", "हिन्दी (Hindi)", "ગુજરાતી (Gujarati)"),
 * marks the active selection clearly, and notifies [onSelectLanguage] immediately on tap.
 */
@Composable
fun SynneraLanguagePickerDialog(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = SynneraTheme.spacing
    val options = listOf(
        AppLanguage.SYSTEM,
        AppLanguage.ENGLISH,
        AppLanguage.HINDI,
        AppLanguage.GUJARATI,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("synnera_language_picker_dialog"),
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        title = {
            Text(
                text = stringResource(id = R.string.language_picker_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                options.forEach { option ->
                    val isSelected = option == selectedLanguage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .semantics {
                                selected = isSelected
                            }
                            .testTag("synnera_language_option_${option.storageKey}")
                            .clickable(
                                role = Role.RadioButton,
                                onClick = {
                                    onSelectLanguage(option)
                                    onDismiss()
                                },
                            )
                            .padding(horizontal = spacing.small, vertical = spacing.small),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null,
                        )
                        Text(
                            text = option.displayLabel(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            SynneraTextButton(
                text = stringResource(id = R.string.action_cancel),
                onClick = onDismiss,
                modifier = Modifier.testTag("synnera_language_picker_cancel"),
            )
        },
    )
}
