package com.synnera.party.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.party.R

/**
 * All navigation destinations for the Synnera Party app, matching the existing PWA structure.
 *
 * Bottom bar tabs: Home, Orders, New (centre action), Designs, More.
 * Second-level destinations: Rates, Brochure, Announcements, Profile, Notifications.
 */
enum class PartyDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val isBottomTab: Boolean,
    val isPrimaryAction: Boolean = false,
    val tabGraphRoute: String? = null,
    val parentRoute: String? = null,
) {
    Home(
        route = "party_home",
        labelRes = R.string.party_nav_home,
        iconRes = DesignSystemR.drawable.ic_synnera_home,
        isBottomTab = true,
        tabGraphRoute = "party_tab_home",
    ),
    Orders(
        route = "party_orders",
        labelRes = R.string.party_nav_orders,
        iconRes = DesignSystemR.drawable.ic_synnera_orders,
        isBottomTab = true,
        tabGraphRoute = "party_tab_orders",
    ),
    NewOrder(
        route = "party_new_order",
        labelRes = R.string.party_nav_new,
        iconRes = DesignSystemR.drawable.ic_synnera_add,
        isBottomTab = true,
        isPrimaryAction = true,
        tabGraphRoute = "party_tab_new_order",
    ),
    Designs(
        route = "party_designs",
        labelRes = R.string.party_nav_designs,
        iconRes = DesignSystemR.drawable.ic_synnera_designs,
        isBottomTab = true,
        tabGraphRoute = "party_tab_designs",
    ),
    More(
        route = "party_more",
        labelRes = R.string.party_nav_more,
        iconRes = DesignSystemR.drawable.ic_synnera_more,
        isBottomTab = true,
        tabGraphRoute = "party_tab_more",
    ),
    Rates(
        route = "party_rates",
        labelRes = R.string.party_nav_rates,
        iconRes = DesignSystemR.drawable.ic_synnera_rates,
        isBottomTab = false,
        parentRoute = "party_more",
    ),
    Brochure(
        route = "party_brochure",
        labelRes = R.string.party_nav_brochure,
        iconRes = DesignSystemR.drawable.ic_synnera_brochure,
        isBottomTab = false,
        parentRoute = "party_more",
    ),
    Announcements(
        route = "party_announcements",
        labelRes = R.string.party_nav_announcements,
        iconRes = DesignSystemR.drawable.ic_synnera_announcements,
        isBottomTab = false,
        parentRoute = "party_more",
    ),
    Profile(
        route = "party_profile",
        labelRes = R.string.party_nav_profile,
        iconRes = DesignSystemR.drawable.ic_synnera_profile,
        isBottomTab = false,
        parentRoute = "party_more",
    ),
    Notifications(
        route = "party_notifications",
        labelRes = R.string.party_nav_notifications,
        iconRes = DesignSystemR.drawable.ic_synnera_notifications,
        isBottomTab = false,
        parentRoute = "party_home",
    );

    companion object {
        val startDestination: PartyDestination = Home

        val bottomBarDestinations: List<PartyDestination> = listOf(
            Home,
            Orders,
            NewOrder,
            Designs,
            More,
        )

        val moreMenuDestinations: List<PartyDestination> = listOf(
            Rates,
            Brochure,
            Announcements,
            Profile,
        )

        fun fromRoute(route: String?): PartyDestination? =
            entries.firstOrNull { it.route == route }
    }
}
