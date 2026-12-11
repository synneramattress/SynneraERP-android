package com.synnera.core.utilities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SynneraUtilitiesTest {

    @Test
    fun `all four Synnera app targets have expected application IDs`() {
        assertEquals(4, SynneraAppTarget.entries.size)
        assertEquals("com.synnera.party", SynneraAppTarget.PARTY.applicationId)
        assertEquals("com.synnera.admin", SynneraAppTarget.ADMIN.applicationId)
        assertEquals("com.synnera.sales", SynneraAppTarget.SALES.applicationId)
        assertEquals("com.synnera.employee", SynneraAppTarget.EMPLOYEE.applicationId)
    }

    @Test
    fun `fromApplicationId resolves known targets and returns null for unknown`() {
        assertEquals(SynneraAppTarget.PARTY, SynneraAppTarget.fromApplicationId("com.synnera.party"))
        assertEquals(SynneraAppTarget.ADMIN, SynneraAppTarget.fromApplicationId("com.synnera.admin"))
        assertEquals(SynneraAppTarget.SALES, SynneraAppTarget.fromApplicationId("com.synnera.sales"))
        assertEquals(SynneraAppTarget.EMPLOYEE, SynneraAppTarget.fromApplicationId("com.synnera.employee"))
        assertNull(SynneraAppTarget.fromApplicationId("com.unknown.app"))
    }

    @Test
    fun `SynneraResult map transforms success and preserves failure`() {
        val success: SynneraResult<Int> = SynneraResult.Success(10)
        val mapped = success.map { it * 2 }
        assertEquals(20, mapped.getOrNull())

        val error = SynneraError.Configuration("Backend not configured in Phase 1.1")
        val failure: SynneraResult<Int> = SynneraResult.Failure(error)
        val mappedFailure = failure.map { it * 2 }
        assertTrue(mappedFailure is SynneraResult.Failure)
        assertEquals(error, (mappedFailure as SynneraResult.Failure).error)
    }

    @Test
    fun `SynneraFormatters normalizes whitespace and validates Indian mobile numbers`() {
        assertEquals("Synnera Mattress LLP", SynneraFormatters.normalizeWhitespace("  Synnera   Mattress\tLLP  "))
        assertTrue(SynneraFormatters.isValidIndianMobile("9876543210"))
        assertTrue(SynneraFormatters.isValidIndianMobile("+91 98765 43210"))
        assertFalse(SynneraFormatters.isValidIndianMobile("1234567890"))
        assertFalse(SynneraFormatters.isValidIndianMobile("98765"))
    }

    @Test
    fun `SynneraFormatters formats INR currency cleanly`() {
        assertEquals("₹1,25,000", SynneraFormatters.formatInr(125000.0, includeDecimals = false))
        assertEquals("₹12,34,567.50", SynneraFormatters.formatInr(1234567.5, includeDecimals = true))
        assertEquals("-₹9,500.00", SynneraFormatters.formatInr(-9500.0, includeDecimals = true))
        assertEquals("₹750", SynneraFormatters.formatInr(750.0, includeDecimals = false))
    }
}
