package com.synnera.employee.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.synnera.core.designsystem.R as DesignSystemR
import com.synnera.employee.R

/**
 * Navigation destinations for the Synnera Employee app based on the existing PWA sections.
 */
enum class EmployeeDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    val isBottomTab: Boolean,
) {
    Home(
        route = "employee_home",
        labelRes = R.string.employee_nav_home,
        iconRes = DesignSystemR.drawable.ic_synnera_home,
        isBottomTab = true,
    ),
    Production(
        route = "employee_production",
        labelRes = R.string.employee_nav_production,
        iconRes = DesignSystemR.drawable.ic_synnera_orders,
        isBottomTab = true,
    ),
    StockCheck(
        route = "employee_stock_check",
        labelRes = R.string.employee_nav_stock_check,
        iconRes = DesignSystemR.drawable.ic_synnera_inventory,
        isBottomTab = true,
    ),
    Notifications(
        route = "employee_notifications",
        labelRes = R.string.employee_nav_notifications,
        iconRes = DesignSystemR.drawable.ic_synnera_notifications,
        isBottomTab = true,
    ),
    Profile(
        route = "employee_profile",
        labelRes = R.string.employee_nav_profile,
        iconRes = DesignSystemR.drawable.ic_synnera_profile,
        isBottomTab = true,
    );

    companion object {
        val startDestination: EmployeeDestination = Home
        val bottomBarDestinations: List<EmployeeDestination> = entries.filter { it.isBottomTab }
    }
}
