package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.foundation.ui.SynneraFoundationShell
import com.synnera.core.utilities.SynneraAppTarget

/**
 * Preview host Activity for the AI Studio emulator.
 * Renders the shared SynneraFoundationShell and allows switching between
 * all four independent application target configurations (:app-party, :app-admin,
 * :app-sales, :app-employee).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val hostViewModel: PreviewHostViewModel = viewModel()
            val state by hostViewModel.uiState.collectAsStateWithLifecycle()

            SynneraTheme {
                SynneraPreviewHost(
                    state = state,
                    onSelectTarget = hostViewModel::selectTarget,
                )
            }
        }
    }
}

@Composable
private fun SynneraPreviewHost(
    state: PreviewHostUiState,
    onSelectTarget: (SynneraAppTarget) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 720.dp

        if (useNavigationRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("synnera_target_navigation_rail"),
                ) {
                    SynneraAppTarget.entries.forEach { target ->
                        val selected = target == state.selectedTarget
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTarget(target) },
                            icon = {
                                Icon(
                                    imageVector = target.navigationIcon(selected),
                                    contentDescription = target.displayName,
                                )
                            },
                            label = { Text(text = stringResource(id = target.labelResId())) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.testTag("nav_target_${target.name.lowercase()}"),
                        )
                    }
                }
                SynneraFoundationShell(
                    snapshot = state.snapshot,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            SynneraFoundationShell(
                snapshot = state.snapshot,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.testTag("synnera_target_navigation_bar"),
                    ) {
                        SynneraAppTarget.entries.forEach { target ->
                            val selected = target == state.selectedTarget
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTarget(target) },
                                icon = {
                                    Icon(
                                        imageVector = target.navigationIcon(selected),
                                        contentDescription = target.displayName,
                                    )
                                },
                                label = { Text(text = stringResource(id = target.labelResId())) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_target_${target.name.lowercase()}"),
                            )
                        }
                    }
                },
            )
        }
    }
}

private fun SynneraAppTarget.labelResId(): Int = when (this) {
    SynneraAppTarget.PARTY -> R.string.nav_party
    SynneraAppTarget.ADMIN -> R.string.nav_admin
    SynneraAppTarget.SALES -> R.string.nav_sales
    SynneraAppTarget.EMPLOYEE -> R.string.nav_employee
}

private fun SynneraAppTarget.navigationIcon(selected: Boolean): ImageVector = when (this) {
    SynneraAppTarget.PARTY -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
    SynneraAppTarget.ADMIN -> if (selected) Icons.Filled.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    SynneraAppTarget.SALES -> if (selected) Icons.Filled.TrendingUp else Icons.Outlined.TrendingUp
    SynneraAppTarget.EMPLOYEE -> if (selected) Icons.Filled.Badge else Icons.Outlined.Badge
}
