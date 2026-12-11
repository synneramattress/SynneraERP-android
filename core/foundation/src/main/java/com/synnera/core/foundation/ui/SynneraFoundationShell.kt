package com.synnera.core.foundation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.components.SynneraBadgeTone
import com.synnera.core.designsystem.components.SynneraBrandHeader
import com.synnera.core.designsystem.components.SynneraKeyValueRow
import com.synnera.core.designsystem.components.SynneraSectionHeader
import com.synnera.core.designsystem.components.SynneraStatusBadge
import com.synnera.core.designsystem.components.SynneraSurfaceCard
import com.synnera.core.designsystem.theme.SynneraBrandColors
import com.synnera.core.designsystem.theme.SynneraSpacing
import com.synnera.core.designsystem.theme.SynneraThemeTokens
import com.synnera.core.foundation.R
import com.synnera.core.foundation.backend.SubsystemBoundaryStatus
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.foundation.state.FoundationSnapshot
import com.synnera.core.foundation.state.SharedModuleDescriptor

/**
 * Reusable Phase 1.1 foundation shell shared across all four Synnera Android applications.
 * Adapts gracefully from compact handsets to medium/expanded tablets and foldables.
 */
@Composable
fun SynneraFoundationShell(
    snapshot: FoundationSnapshot,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = topBar,
        bottomBar = bottomBar,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isExpandedWidth = maxWidth >= 720.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("synnera_foundation_scroll"),
                contentPadding = PaddingValues(
                    horizontal = if (isExpandedWidth) SynneraSpacing.xl else SynneraSpacing.md,
                    vertical = SynneraSpacing.md,
                ),
                verticalArrangement = Arrangement.spacedBy(SynneraSpacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item(key = "brand_header") {
                    SynneraBrandHeader(
                        appTitle = snapshot.appConfig.displayName,
                        applicationId = snapshot.appConfig.applicationId,
                        badgeLabel = snapshot.appConfig.phaseLabel,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }

                if (isExpandedWidth) {
                    item(key = "expanded_row_primary") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 960.dp),
                            horizontalArrangement = Arrangement.spacedBy(SynneraSpacing.md),
                        ) {
                            IdentitySectionCard(
                                config = snapshot.appConfig,
                                modifier = Modifier.weight(1f),
                            )
                            SharedModulesCard(
                                modules = snapshot.linkedModules,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item(key = "expanded_row_secondary") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 960.dp),
                            horizontalArrangement = Arrangement.spacedBy(SynneraSpacing.md),
                        ) {
                            BackendBoundaryCard(
                                boundaries = snapshot.backendBoundaries,
                                modifier = Modifier.weight(1f),
                            )
                            BrandSystemCard(
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    item(key = "identity_card") {
                        IdentitySectionCard(
                            config = snapshot.appConfig,
                            modifier = Modifier.widthIn(max = 600.dp),
                        )
                    }
                    item(key = "modules_card") {
                        SharedModulesCard(
                            modules = snapshot.linkedModules,
                            modifier = Modifier.widthIn(max = 600.dp),
                        )
                    }
                    item(key = "backend_card") {
                        BackendBoundaryCard(
                            boundaries = snapshot.backendBoundaries,
                            modifier = Modifier.widthIn(max = 600.dp),
                        )
                    }
                    item(key = "brand_card") {
                        BrandSystemCard(
                            modifier = Modifier.widthIn(max = 600.dp),
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(SynneraSpacing.xs))
                }
            }
        }
    }
}

@Composable
private fun IdentitySectionCard(
    config: SynneraAppConfig,
    modifier: Modifier = Modifier,
) {
    SynneraSurfaceCard(
        modifier = modifier.testTag("identity_section_card"),
    ) {
        SynneraSectionHeader(
            title = stringResource(id = R.string.foundation_section_identity_title),
            subtitle = stringResource(id = R.string.foundation_section_identity_subtitle),
            icon = Icons.Outlined.VerifiedUser,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SynneraKeyValueRow(
            label = stringResource(id = R.string.foundation_label_target_app),
            value = config.displayName,
        )
        SynneraKeyValueRow(
            label = stringResource(id = R.string.foundation_label_application_id),
            value = config.applicationId,
        )
        SynneraKeyValueRow(
            label = stringResource(id = R.string.foundation_label_gradle_module),
            value = config.target.moduleName,
        )
        SynneraKeyValueRow(
            label = stringResource(id = R.string.foundation_label_version),
            value = config.formattedVersion,
        )
        SynneraKeyValueRow(
            label = stringResource(id = R.string.foundation_label_build_type),
            value = if (config.isDebugBuild) {
                stringResource(id = R.string.foundation_build_debug)
            } else {
                stringResource(id = R.string.foundation_build_release)
            },
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(SynneraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.foundation_label_audience),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = config.target.audienceSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SharedModulesCard(
    modules: List<SharedModuleDescriptor>,
    modifier: Modifier = Modifier,
) {
    SynneraSurfaceCard(
        modifier = modifier.testTag("shared_modules_card"),
    ) {
        SynneraSectionHeader(
            title = stringResource(id = R.string.foundation_section_modules_title),
            subtitle = stringResource(id = R.string.foundation_section_modules_subtitle),
            icon = Icons.Outlined.Layers,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        modules.forEachIndexed { index, descriptor ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = SynneraSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = descriptor.modulePath,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = descriptor.responsibility,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SynneraStatusBadge(
                    label = stringResource(id = R.string.foundation_badge_linked),
                    tone = SynneraBadgeTone.READY,
                )
            }
            if (index < modules.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun BackendBoundaryCard(
    boundaries: List<SubsystemBoundaryStatus>,
    modifier: Modifier = Modifier,
) {
    SynneraSurfaceCard(
        modifier = modifier.testTag("backend_boundary_card"),
    ) {
        SynneraSectionHeader(
            title = stringResource(id = R.string.foundation_section_backend_title),
            subtitle = stringResource(id = R.string.foundation_section_backend_subtitle),
            icon = Icons.Outlined.CloudOff,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        boundaries.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = SynneraSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = item.architectureNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SynneraStatusBadge(
                    label = stringResource(id = R.string.foundation_badge_deferred),
                    tone = SynneraBadgeTone.PENDING,
                )
            }
            if (index < boundaries.lastIndex) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
        }

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(id = R.string.foundation_backend_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(SynneraSpacing.sm),
            )
        }
    }
}

@Composable
private fun BrandSystemCard(
    modifier: Modifier = Modifier,
) {
    val extended = SynneraThemeTokens.extendedColors
    SynneraSurfaceCard(
        modifier = modifier.testTag("brand_system_card"),
    ) {
        SynneraSectionHeader(
            title = stringResource(id = R.string.foundation_section_brand_title),
            subtitle = stringResource(id = R.string.foundation_section_brand_subtitle),
            icon = Icons.Outlined.Palette,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SynneraSpacing.sm),
        ) {
            BrandColorSwatch(
                label = stringResource(id = R.string.foundation_swatch_purple_label),
                hex = SynneraBrandColors.PRIMARY_PURPLE_HEX,
                swatchColor = extended.brandPurple,
                onSwatchColor = Color.White,
                modifier = Modifier.weight(1f),
            )
            BrandColorSwatch(
                label = stringResource(id = R.string.foundation_swatch_gold_label),
                hex = SynneraBrandColors.GOLD_HEX,
                swatchColor = extended.brandGold,
                onSwatchColor = extended.onBrandGold,
                modifier = Modifier.weight(1f),
            )
        }
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(SynneraSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.foundation_typography_sample_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(id = R.string.foundation_typography_sample_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BrandColorSwatch(
    label: String,
    hex: String,
    swatchColor: Color,
    onSwatchColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = swatchColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(SynneraSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 3.dp)
                    .background(onSwatchColor.copy(alpha = 0.7f), RoundedCornerShape(2.dp)),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = onSwatchColor,
            )
            Text(
                text = hex,
                style = MaterialTheme.typography.labelMedium,
                color = onSwatchColor.copy(alpha = 0.85f),
            )
        }
    }
}
