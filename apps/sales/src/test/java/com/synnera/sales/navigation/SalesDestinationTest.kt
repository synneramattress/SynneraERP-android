package com.synnera.sales.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SalesDestinationTest {

    @Test
    fun destinationsHaveUniqueRoutesAndValidStartAndBottomTabs() {
        val all = SalesDestination.entries
        assertEquals(7, all.size)

        val routes = all.map { it.route }
        assertEquals("Duplicate Sales routes detected", routes.size, routes.toSet().size)
        assertTrue(SalesDestination.startDestination in all)
        assertEquals(SalesDestination.Home, SalesDestination.startDestination)
        assertTrue(SalesDestination.bottomBarDestinations.isNotEmpty())
        assertTrue(SalesDestination.bottomBarDestinations.all { it.route in routes })
        assertTrue(all.all { it.route.isNotBlank() && it.labelRes != 0 && it.iconRes != 0 })
    }
}
