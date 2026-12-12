package com.synnera.party.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PartyDestinationAndBackPolicyTest {

    @Test
    fun destinationsHaveUniqueRoutesAndValidBottomAndMoreLists() {
        val all = PartyDestination.entries
        assertEquals(10, all.size)

        val routes = all.map { it.route }
        assertEquals("Duplicate Party routes detected", routes.size, routes.toSet().size)

        val bottomTabs = PartyDestination.bottomBarDestinations
        assertEquals(5, bottomTabs.size)
        assertEquals(
            listOf(
                PartyDestination.Home,
                PartyDestination.Orders,
                PartyDestination.NewOrder,
                PartyDestination.Designs,
                PartyDestination.More,
            ),
            bottomTabs,
        )
        assertTrue(PartyDestination.startDestination == PartyDestination.Home)
        assertTrue(PartyDestination.startDestination in bottomTabs)

        val tabGraphs = bottomTabs.mapNotNull { it.tabGraphRoute }
        assertEquals(5, tabGraphs.size)
        assertEquals("Duplicate tab graph routes detected", tabGraphs.size, tabGraphs.toSet().size)

        assertEquals(
            listOf(
                PartyDestination.Rates,
                PartyDestination.Brochure,
                PartyDestination.Announcements,
                PartyDestination.Profile,
            ),
            PartyDestination.moreMenuDestinations,
        )

        assertTrue(all.all { it.route.isNotBlank() && it.labelRes != 0 && it.iconRes != 0 })
        assertEquals(1, bottomTabs.count { it.isPrimaryAction })
        assertTrue(PartyDestination.NewOrder.isPrimaryAction)
    }

    @Test
    fun secondLevelBackReturnsToParent() {
        var state = PartyNavigationState()
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.More)
        state = PartyBackNavigationPolicy.openSecondLevel(state, PartyDestination.Rates)
        assertEquals(PartyDestination.Rates, state.currentDestination)

        val backOutcome = PartyBackNavigationPolicy.navigateBack(state)
        assertTrue(backOutcome is PartyBackOutcome.Navigated)
        val afterBack = (backOutcome as PartyBackOutcome.Navigated).state
        assertEquals(PartyDestination.More, afterBack.activeTab)
        assertEquals(PartyDestination.More, afterBack.currentDestination)
    }

    @Test
    fun backOnNonHomeTabReturnsToHomeAndBackOnHomeExitsApp() {
        var state = PartyNavigationState()
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.Orders)
        assertEquals(PartyDestination.Orders, state.currentDestination)

        val firstBack = PartyBackNavigationPolicy.navigateBack(state)
        assertTrue(firstBack is PartyBackOutcome.Navigated)
        val atHome = (firstBack as PartyBackOutcome.Navigated).state
        assertEquals(PartyDestination.Home, atHome.activeTab)
        assertEquals(PartyDestination.Home, atHome.currentDestination)

        val secondBack = PartyBackNavigationPolicy.navigateBack(atHome)
        assertEquals(PartyBackOutcome.ExitApp, secondBack)
    }

    @Test
    fun switchingTabsPreservesPerTabBackStacksAndReselectingResetsToTabRoot() {
        var state = PartyNavigationState()
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.More)
        state = PartyBackNavigationPolicy.openSecondLevel(state, PartyDestination.Brochure)
        assertEquals(PartyDestination.Brochure, state.currentDestination)

        // Switch away to Orders and push Notifications
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.Orders)
        state = PartyBackNavigationPolicy.openSecondLevel(state, PartyDestination.Notifications)
        assertEquals(PartyDestination.Notifications, state.currentDestination)

        // Return to More -> Brochure state is preserved
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.More)
        assertEquals(PartyDestination.Brochure, state.currentDestination)

        // Re-select active More tab -> returns to More root
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.More)
        assertEquals(PartyDestination.More, state.currentDestination)

        // Return to Orders -> Notifications state is still preserved
        state = PartyBackNavigationPolicy.selectTab(state, PartyDestination.Orders)
        assertEquals(PartyDestination.Notifications, state.currentDestination)
    }
}
