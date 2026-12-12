package com.synnera.admin.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.synnera.admin.R
import com.synnera.core.designsystem.R as DesignSystemR

/**
 * Top-level group destinations for the Synnera Admin app (group placeholders only in Part 3.1).
 */
enum class AdminDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    Home(
        route = "admin_home",
        labelRes = R.string.admin_nav_home,
        iconRes = DesignSystemR.drawable.ic_synnera_home,
    ),
    Orders(
        route = "admin_orders",
        labelRes = R.string.admin_nav_orders,
        iconRes = DesignSystemR.drawable.ic_synnera_orders,
    ),
    Parties(
        route = "admin_parties",
        labelRes = R.string.admin_nav_parties,
        iconRes = DesignSystemR.drawable.ic_synnera_group,
    ),
    ProductsAndRates(
        route = "admin_products_and_rates",
        labelRes = R.string.admin_nav_products_and_rates,
        iconRes = DesignSystemR.drawable.ic_synnera_rates,
    ),
    Purchase(
        route = "admin_purchase",
        labelRes = R.string.admin_nav_purchase,
        iconRes = DesignSystemR.drawable.ic_synnera_brochure,
    ),
    Stock(
        route = "admin_stock",
        labelRes = R.string.admin_nav_stock,
        iconRes = DesignSystemR.drawable.ic_synnera_inventory,
    ),
    Finance(
        route = "admin_finance",
        labelRes = R.string.admin_nav_finance,
        iconRes = DesignSystemR.drawable.ic_synnera_finance,
    ),
    Reports(
        route = "admin_reports",
        labelRes = R.string.admin_nav_reports,
        iconRes = DesignSystemR.drawable.ic_synnera_reports,
    ),
    Settings(
        route = "admin_settings",
        labelRes = R.string.admin_nav_settings,
        iconRes = DesignSystemR.drawable.ic_synnera_settings,
    );

    companion object {
        val startDestination: AdminDestination = Home
        val topLevelGroups: List<AdminDestination> = entries.toList()
    }
}
