package com.synnera.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.designsystem.theme.SynneraThemeMode
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment

/**
 * Shared placeholder screen used by all four Synnera apps during Phase 1.
 *
 * Uses SynneraTheme brand tokens exclusively (purple primary, gold accent, semantic status
 * badges, spacing, shapes, and scalable system typography). Scrollable and readable on
 * compact phones and large accessibility font sizes.
 */
@Composable
fun FoundationPlaceholderScreen(
    appInfo: SynneraAppInfo,
    modifier: Modifier = Modifier,
    themeMode: SynneraThemeMode? = null,
) {
    if (themeMode != null) {
        SynneraTheme(mode = themeMode) {
            FoundationPlaceholderContent(appInfo = appInfo, modifier = modifier)
        }
    } else {
        FoundationPlaceholderContent(appInfo = appInfo, modifier = modifier)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundationPlaceholderContent(
    appInfo: SynneraAppInfo,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val environmentLabel = when (appInfo.environment) {
        SynneraEnvironment.TEST -> stringResource(id = R.string.environment_test)
        SynneraEnvironment.MAIN -> stringResource(id = R.string.environment_main)
    }
    val envBadgeContainer = when (appInfo.environment) {
        SynneraEnvironment.TEST -> extendedColors.brandGold
        SynneraEnvironment.MAIN -> MaterialTheme.colorScheme.primaryContainer
    }
    val envBadgeContent = when (appInfo.environment) {
        SynneraEnvironment.TEST -> extendedColors.onBrandGold
        SynneraEnvironment.MAIN -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.extraLarge),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .testTag("foundation_placeholder_card"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                // Signature Synnera gold top accent strip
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
                            text = appInfo.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("app_name_text"),
                        )
                        Text(
                            text = stringResource(id = R.string.brand_tagline),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("brand_tagline_text"),
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.small),
                        verticalArrangement = Arrangement.spacedBy(spacing.small),
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = extendedColors.successContainer,
                        ) {
                            Text(
                                text = stringResource(id = R.string.foundation_status_ready),
                                style = MaterialTheme.typography.labelLarge,
                                color = extendedColors.onSuccessContainer,
                                modifier = Modifier
                                    .padding(horizontal = spacing.medium, vertical = spacing.small)
                                    .testTag("foundation_ready_text"),
                            )
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = envBadgeContainer,
                        ) {
                            Text(
                                text = environmentLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = envBadgeContent,
                                modifier = Modifier
                                    .padding(horizontal = spacing.medium, vertical = spacing.small)
                                    .testTag("environment_badge_text"),
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                        InfoRow(
                            label = stringResource(id = R.string.label_environment),
                            value = environmentLabel,
                            valueTag = "environment_value",
                        )
                        InfoRow(
                            label = stringResource(id = R.string.label_version_name),
                            value = appInfo.versionName,
                            valueTag = "version_name_value",
                        )
                        InfoRow(
                            label = stringResource(id = R.string.label_version_code),
                            value = appInfo.versionCode.toString(),
                            valueTag = "version_code_value",
                        )
                        InfoRow(
                            label = stringResource(id = R.string.label_application_id),
                            value = appInfo.applicationId,
                            valueTag = "application_id_value",
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.extraSmall))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueTag: String,
) {
    val spacing = SynneraTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(0.55f)
                .testTag(valueTag),
        )
    }
}
