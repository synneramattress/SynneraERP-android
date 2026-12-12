package com.synnera.admin.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.theme.SynneraTheme

/**
 * Compile-ready navigation graph skeleton for Synnera Admin.
 * Not wired to login or launcher yet; will be mounted behind verified Admin session in a later phase.
 */
@Composable
fun AdminNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val spacing = SynneraTheme.spacing

    NavHost(
        navController = navController,
        startDestination = AdminDestination.startDestination.route,
        modifier = modifier.fillMaxSize(),
    ) {
        AdminDestination.topLevelGroups.forEach { destination ->
            composable(route = destination.route) {
                Box(modifier = Modifier.padding(spacing.large)) {
                    SynneraPlaceholderDestination(
                        title = stringResource(id = destination.labelRes),
                    )
                }
            }
        }
    }
}
