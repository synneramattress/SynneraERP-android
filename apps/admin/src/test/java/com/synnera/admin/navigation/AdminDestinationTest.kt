package com.synnera.admin.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminDestinationTest {

    @Test
    fun destinationsHaveUniqueRoutesAndValidStartDestination() {
        val all = AdminDestination.entries
        assertEquals(9, all.size)

        val routes = all.map { it.route }
        assertEquals("Duplicate Admin routes detected", routes.size, routes.toSet().size)
        assertTrue(AdminDestination.startDestination in all)
        assertEquals(AdminDestination.Home, AdminDestination.startDestination)
        assertTrue(AdminDestination.topLevelGroups.all { it in all })
        assertTrue(all.all { it.route.isNotBlank() && it.labelRes != 0 && it.iconRes != 0 })
    }
}
