package com.synnera.sales.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.sales.R

/**
 * Navigation destinations for the Synnera Sales app based on the existing PWA sections.
 */
enum class SalesDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val isBottomTab: Boolean,
) {
    Home(
        route = "sales_home",
        labelRes = R.string.sales_nav_home,
        iconRes = DesignSystemR.drawable.ic_synnera_home,
        isBottomTab = true,
    ),
    Customers(
        route = "sales_customers",
        labelRes = R.string.sales_nav_customers,
        iconRes = DesignSystemR.drawable.ic_synnera_group,
        isBottomTab = true,
    ),
    Prospects(
        route = "sales_prospects",
        labelRes = R.string.sales_nav_prospects,
        iconRes = DesignSystemR.drawable.ic_synnera_designs,
        isBottomTab = true,
    ),
    Orders(
        route = "sales_orders",
        labelRes = R.string.sales_nav_orders,
        iconRes = DesignSystemR.drawable.ic_synnera_orders,
        isBottomTab = true,
    ),
    FollowUps(
        route = "sales_follow_ups",
        labelRes = R.string.sales_nav_follow_ups,
        iconRes = DesignSystemR.drawable.ic_synnera_reports,
        isBottomTab = false,
    ),
    Commission(
        route = "sales_commission",
        labelRes = R.string.sales_nav_commission,
        iconRes = DesignSystemR.drawable.ic_synnera_finance,
        isBottomTab = false,
    ),
    Profile(
        route = "sales_profile",
        labelRes = R.string.sales_nav_profile,
        iconRes = DesignSystemR.drawable.ic_synnera_profile,
        isBottomTab = true,
    );

    companion object {
        val startDestination: SalesDestination = Home
        val bottomBarDestinations: List<SalesDestination> = entries.filter { it.isBottomTab }
    }
}
