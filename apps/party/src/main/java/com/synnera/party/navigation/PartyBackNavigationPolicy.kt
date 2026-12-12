package com.synnera.party.navigation

/**
 * Pure-Kotlin state machine encoding Synnera Party's tab and back-navigation rules:
 * - Each bottom tab maintains its own independent back stack.
 * - Back on a second-level destination returns to its parent within the active tab.
 * - Back on a non-Home bottom tab returns to Home.
 * - Back on Home exits the app.
 */
data class PartyNavigationState(
    val activeTab: PartyDestination = PartyDestination.startDestination,
    val tabStacks: Map<PartyDestination, List<PartyDestination>> =
        PartyDestination.bottomBarDestinations.associateWith { listOf(it) },
) {
    val currentDestination: PartyDestination
        get() = tabStacks[activeTab]?.lastOrNull() ?: activeTab
}

sealed interface PartyBackOutcome {
    data class Navigated(val state: PartyNavigationState) : PartyBackOutcome
    data object ExitApp : PartyBackOutcome
}

object PartyBackNavigationPolicy {

    fun selectTab(
        state: PartyNavigationState,
        tab: PartyDestination,
    ): PartyNavigationState {
        require(tab.isBottomTab) { "Only bottom-bar destinations may be selected as tabs: $tab" }
        if (state.activeTab == tab) {
            val resetStack = state.tabStacks + (tab to listOf(tab))
            return state.copy(tabStacks = resetStack)
        }
        val ensuredStacks = if (tab in state.tabStacks) {
            state.tabStacks
        } else {
            state.tabStacks + (tab to listOf(tab))
        }
        return state.copy(
            activeTab = tab,
            tabStacks = ensuredStacks,
        )
    }

    fun openSecondLevel(
        state: PartyNavigationState,
        destination: PartyDestination,
    ): PartyNavigationState {
        require(!destination.isBottomTab) { "Expected a second-level destination: $destination" }
        val currentStack = state.tabStacks[state.activeTab] ?: listOf(state.activeTab)
        if (currentStack.lastOrNull() == destination) {
            return state
        }
        val updatedStack = currentStack + destination
        return state.copy(
            tabStacks = state.tabStacks + (state.activeTab to updatedStack),
        )
    }

    fun navigateBack(state: PartyNavigationState): PartyBackOutcome {
        val currentStack = state.tabStacks[state.activeTab] ?: listOf(state.activeTab)
        if (currentStack.size > 1) {
            val poppedStack = currentStack.dropLast(1)
            return PartyBackOutcome.Navigated(
                state.copy(
                    tabStacks = state.tabStacks + (state.activeTab to poppedStack),
                ),
            )
        }

        if (state.activeTab != PartyDestination.startDestination) {
            return PartyBackOutcome.Navigated(
                state.copy(activeTab = PartyDestination.startDestination),
            )
        }

        return PartyBackOutcome.ExitApp
    }
}
