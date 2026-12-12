package com.synnera.core.designsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.gallery.SynneraComponentGallery
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.designsystem.theme.SynneraThemeMode
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment

/**
 * Shared placeholder screen used by all four Synnera apps during Phase 1.
 *
 * Uses SynneraTheme brand tokens exclusively. In the Test environment only, offers a
 * "Component gallery" button (using simple in-screen state, no navigation library) to
 * preview every shared UI component. In the Main environment, the button is not shown.
 */
@Composable
fun FoundationPlaceholderScreen(
    appInfo: SynneraAppInfo,
    modifier: Modifier = Modifier,
    themeMode: SynneraThemeMode? = null,
    backendProjectId: String? = null,
) {
    if (themeMode != null) {
        SynneraTheme(mode = themeMode) {
            FoundationPlaceholderContent(
                appInfo = appInfo,
                backendProjectId = backendProjectId,
                modifier = modifier,
            )
        }
    } else {
        FoundationPlaceholderContent(
            appInfo = appInfo,
            backendProjectId = backendProjectId,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoundationPlaceholderContent(
    appInfo: SynneraAppInfo,
    backendProjectId: String?,
    modifier: Modifier = Modifier,
) {
    val isTestEnvironment = appInfo.environment == SynneraEnvironment.TEST
    var showGallery by rememberSaveable { mutableStateOf(false) }

    if (isTestEnvironment && showGallery) {
        BackHandler { showGallery = false }
        SynneraComponentGallery(
            onBackClick = { showGallery = false },
            modifier = modifier,
        )
        return
    }

    val spacing = SynneraTheme.spacing
    val extendedColors = SynneraTheme.extendedColors
    val environmentLabel = when (appInfo.environment) {
        SynneraEnvironment.TEST -> stringResource(id = R.string.environment_test)
        SynneraEnvironment.MAIN -> stringResource(id = R.string.environment_main)
    }
    val envBadgeType = when (appInfo.environment) {
        SynneraEnvironment.TEST -> SynneraStatusType.Gold
        SynneraEnvironment.MAIN -> SynneraStatusType.Info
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
                        SynneraStatusBadge(
                            text = stringResource(id = R.string.foundation_status_ready),
                            type = SynneraStatusType.Success,
                            modifier = Modifier.testTag("foundation_ready_text"),
                        )
                        SynneraStatusBadge(
                            text = environmentLabel,
                            type = envBadgeType,
                            modifier = Modifier.testTag("environment_badge_text"),
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                        SynneraKeyValueRow(
                            label = stringResource(id = R.string.label_environment),
                            value = environmentLabel,
                            valueTestTag = "environment_value",
                        )
                        SynneraKeyValueRow(
                            label = stringResource(id = R.string.label_version_name),
                            value = appInfo.versionName,
                            valueTestTag = "version_name_value",
                        )
                        SynneraKeyValueRow(
                            label = stringResource(id = R.string.label_version_code),
                            value = appInfo.versionCode.toString(),
                            valueTestTag = "version_code_value",
                        )
                        SynneraKeyValueRow(
                            label = stringResource(id = R.string.label_application_id),
                            value = appInfo.applicationId,
                            valueTestTag = "application_id_value",
                        )
                        SynneraKeyValueRow(
                            label = stringResource(id = R.string.label_backend_project),
                            value = backendProjectId?.takeIf { it.isNotBlank() }
                                ?: stringResource(id = R.string.backend_not_connected),
                            valueTestTag = "backend_project_value",
                        )
                    }

                    if (isTestEnvironment) {
                        SynneraPrimaryButton(
                            text = stringResource(id = R.string.action_open_component_gallery),
                            onClick = { showGallery = true },
                            fullWidth = true,
                            modifier = Modifier.testTag("open_component_gallery_button"),
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.extraSmall))
                }
            }
        }
    }
}
