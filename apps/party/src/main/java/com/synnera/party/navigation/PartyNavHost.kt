package com.synnera.party.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.core.designsystem.component.SynneraBottomBar
import com.synnera.core.designsystem.component.SynneraBottomBarItem
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraTopBar
import com.synnera.core.designsystem.component.SynneraTopBarAction
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.R
import com.synnera.party.feature.home.ui.PartyHomePlaceholderScreen
import com.synnera.party.feature.more.ui.PartyMoreScreen
import com.synnera.party.feature.profile.ui.PartyProfilePlaceholderScreen

/**
 * Verified-session navigation shell for Synnera Party.
 *
 * Mounted ONLY when [SessionUiState.Ready] is active (carrying [VerifiedSessionAccess]).
 * Each bottom tab owns an independent saved back stack; Back on a second-level screen returns
 * to its parent; Back on a non-Home tab returns to Home; Back on Home exits the app.
 */
@Composable
fun PartyNavHost(
    appInfo: SynneraAppInfo,
    access: VerifiedSessionAccess,
    backendProjectId: String?,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onLanguageSelected: (AppLanguage) -> Unit = {},
    notificationCount: Int = 0,
    profileExtraActions: (@Composable () -> Unit)? = null,
) {
    val spacing = SynneraTheme.spacing
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentNavDestination = backStackEntry?.destination
    val currentDestination = PartyDestination.fromRoute(currentNavDestination?.route)
        ?: PartyDestination.startDestination

    val isSecondLevel = !currentDestination.isBottomTab
    val topBarTitle = if (currentDestination == PartyDestination.Home) {
        appInfo.appName
    } else {
        stringResource(id = currentDestination.labelRes)
    }

    val trailingTopBarActions = listOf(
        SynneraTopBarAction(
            id = "profile",
            iconRes = DesignSystemR.drawable.ic_synnera_profile,
            contentDescription = stringResource(id = R.string.party_nav_profile),
            testTag = "party_top_bar_profile",
            onClick = {
                if (currentDestination != PartyDestination.Profile) {
                    navController.navigate(PartyDestination.Profile.route) {
                        launchSingleTop = true
                    }
                }
            },
        ),
    )

    val bottomItems = PartyDestination.bottomBarDestinations.map { tab ->
        val selected = isTabSelected(
            tab = tab,
            currentNavDestination = currentNavDestination,
            currentDestination = currentDestination,
        )
        SynneraBottomBarItem(
            id = tab.route,
            label = stringResource(id = tab.labelRes),
            iconRes = tab.iconRes,
            selected = selected,
            isPrimaryAction = tab.isPrimaryAction,
            testTag = "party_bottom_tab_${tab.route}",
            onClick = {
                val graphRoute = requireNotNull(tab.tabGraphRoute)
                if (selected && currentDestination != tab) {
                    val popped = navController.popBackStack(tab.route, inclusive = false)
                    if (!popped) {
                        navigateToTab(navController, graphRoute)
                    }
                } else if (!selected) {
                    navigateToTab(navController, graphRoute)
                }
            },
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("party_nav_host"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            SynneraTopBar(
                title = topBarTitle,
                notificationCount = notificationCount,
                notificationContentDescription = stringResource(id = R.string.party_nav_notifications),
                onNotificationClick = {
                    if (currentDestination != PartyDestination.Notifications) {
                        navController.navigate(PartyDestination.Notifications.route) {
                            launchSingleTop = true
                        }
                    }
                },
                notificationTestTag = "party_top_bar_notifications",
                onBackClick = if (isSecondLevel) {
                    { navController.popBackStack() }
                } else {
                    null
                },
                trailingActions = trailingTopBarActions,
            )
        },
        bottomBar = {
            SynneraBottomBar(
                items = bottomItems,
                modifier = Modifier.testTag("party_bottom_bar"),
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = requireNotNull(PartyDestination.Home.tabGraphRoute),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            navigation(
                route = requireNotNull(PartyDestination.Home.tabGraphRoute),
                startDestination = PartyDestination.Home.route,
            ) {
                composable(route = PartyDestination.Home.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        PartyHomePlaceholderScreen(profile = access.profile)
                    }
                }
            }

            navigation(
                route = requireNotNull(PartyDestination.Orders.tabGraphRoute),
                startDestination = PartyDestination.Orders.route,
            ) {
                composable(route = PartyDestination.Orders.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_orders),
                            partReference = stringResource(id = R.string.party_placeholder_ref_orders),
                            modifier = Modifier.testTag("party_orders_screen"),
                        )
                    }
                }
            }

            navigation(
                route = requireNotNull(PartyDestination.NewOrder.tabGraphRoute),
                startDestination = PartyDestination.NewOrder.route,
            ) {
                composable(route = PartyDestination.NewOrder.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_new_order_title),
                            partReference = stringResource(id = R.string.party_placeholder_ref_new_order),
                            modifier = Modifier.testTag("party_new_order_screen"),
                        )
                    }
                }
            }

            navigation(
                route = requireNotNull(PartyDestination.Designs.tabGraphRoute),
                startDestination = PartyDestination.Designs.route,
            ) {
                composable(route = PartyDestination.Designs.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_designs),
                            partReference = stringResource(id = R.string.party_placeholder_ref_designs),
                            modifier = Modifier.testTag("party_designs_screen"),
                        )
                    }
                }
            }

            navigation(
                route = requireNotNull(PartyDestination.More.tabGraphRoute),
                startDestination = PartyDestination.More.route,
            ) {
                composable(route = PartyDestination.More.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        PartyMoreScreen(
                            onDestinationClick = { destination ->
                                navController.navigate(destination.route) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                }

                composable(route = PartyDestination.Rates.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_rates),
                            partReference = stringResource(id = R.string.party_placeholder_ref_rates),
                            modifier = Modifier.testTag("party_rates_screen"),
                        )
                    }
                }

                composable(route = PartyDestination.Brochure.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_brochure),
                            partReference = stringResource(id = R.string.party_placeholder_ref_brochure),
                            modifier = Modifier.testTag("party_brochure_screen"),
                        )
                    }
                }

                composable(route = PartyDestination.Announcements.route) {
                    PartyScrollablePage(horizontalPadding = spacing.large) {
                        SynneraPlaceholderDestination(
                            title = stringResource(id = R.string.party_nav_announcements),
                            partReference = stringResource(id = R.string.party_placeholder_ref_announcements),
                            modifier = Modifier.testTag("party_announcements_screen"),
                        )
                    }
                }
            }

            composable(route = PartyDestination.Profile.route) {
                PartyScrollablePage(horizontalPadding = spacing.large) {
                    PartyProfilePlaceholderScreen(
                        appInfo = appInfo,
                        profile = access.profile,
                        backendProjectId = backendProjectId,
                        onSignOutClick = onSignOutClick,
                        currentLanguage = currentLanguage,
                        onLanguageSelected = onLanguageSelected,
                        extraActions = profileExtraActions,
                    )
                }
            }

            composable(route = PartyDestination.Notifications.route) {
                PartyScrollablePage(horizontalPadding = spacing.large) {
                    SynneraPlaceholderDestination(
                        title = stringResource(id = R.string.party_nav_notifications),
                        partReference = stringResource(id = R.string.party_placeholder_ref_notifications),
                        modifier = Modifier.testTag("party_notifications_screen"),
                    )
                }
            }
        }
    }
}

private fun navigateToTab(
    navController: NavHostController,
    tabGraphRoute: String,
) {
    navController.navigate(tabGraphRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private fun isTabSelected(
    tab: PartyDestination,
    currentNavDestination: NavDestination?,
    currentDestination: PartyDestination,
): Boolean {
    val tabGraphRoute = tab.tabGraphRoute ?: return false
    if (currentNavDestination?.hierarchy?.any { it.route == tabGraphRoute } == true) {
        return true
    }
    if (currentDestination == PartyDestination.Profile && tab == PartyDestination.More) {
        return true
    }
    return false
}

@Composable
private fun PartyScrollablePage(
    horizontalPadding: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = horizontalPadding),
        ) {
            content()
        }
    }
}
