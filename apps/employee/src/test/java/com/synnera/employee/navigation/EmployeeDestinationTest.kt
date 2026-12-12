package com.synnera.employee.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmployeeDestinationTest {

    @Test
    fun destinationsHaveUniqueRoutesAndValidStartAndBottomTabs() {
        val all = EmployeeDestination.entries
        assertEquals(5, all.size)

        val routes = all.map { it.route }
        assertEquals("Duplicate Employee routes detected", routes.size, routes.toSet().size)
        assertTrue(EmployeeDestination.startDestination in all)
        assertEquals(EmployeeDestination.Home, EmployeeDestination.startDestination)
        assertEquals(5, EmployeeDestination.bottomBarDestinations.size)
        assertTrue(EmployeeDestination.bottomBarDestinations.all { it.route in routes })
        assertTrue(all.all { it.route.isNotBlank() && it.labelRes != 0 && it.iconRes != 0 })
    }
}
