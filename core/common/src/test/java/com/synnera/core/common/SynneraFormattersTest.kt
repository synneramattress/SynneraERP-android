package com.synnera.core.common

import com.synnera.core.domain.SynneraFormatters
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId

class SynneraFormattersTest {

    private val ist = ZoneId.of("Asia/Kolkata")
    private val utc = ZoneId.of("UTC")

    @Test
    fun formatAmountInrHandlesExactIndianGroupingWholeDecimalNegativeAndInvalidValues() {
        assertEquals("₹0", SynneraFormatters.formatAmountInr(0L))
        assertEquals("₹0", SynneraFormatters.formatAmountInr(0.0))
        assertEquals("₹0", SynneraFormatters.formatAmountInr(-0.0))
        assertEquals("₹0", SynneraFormatters.formatAmountInr(BigDecimal("-0.001")))

        assertEquals("₹1", SynneraFormatters.formatAmountInr(1L))
        assertEquals("₹999", SynneraFormatters.formatAmountInr(999L))
        assertEquals("₹1,000", SynneraFormatters.formatAmountInr(1000L))
        assertEquals("₹10,000", SynneraFormatters.formatAmountInr(10000L))
        assertEquals("₹1,00,000", SynneraFormatters.formatAmountInr(100000L))
        assertEquals("₹1,23,456", SynneraFormatters.formatAmountInr(123456.0))
        assertEquals("₹1,23,456.50", SynneraFormatters.formatAmountInr(123456.5))
        assertEquals("₹1,23,456.05", SynneraFormatters.formatAmountInr(BigDecimal("123456.05")))
        assertEquals("₹12,34,567.89", SynneraFormatters.formatAmountInr(1234567.89))
        assertEquals("₹1,00,00,000", SynneraFormatters.formatAmountInr(10000000L))

        // Rounding at 2 decimal places
        assertEquals("₹1,000", SynneraFormatters.formatAmountInr(BigDecimal("999.999")))
        assertEquals("₹99.95", SynneraFormatters.formatAmountInr(BigDecimal("99.946")))

        // Negative values with leading minus
        assertEquals("-₹1,23,456", SynneraFormatters.formatAmountInr(-123456L))
        assertEquals("-₹1,23,456.50", SynneraFormatters.formatAmountInr(-123456.5))
        assertEquals("-₹12,34,567.89", SynneraFormatters.formatAmountInr(BigDecimal("-1234567.89")))

        // Null / NaN / Infinite
        assertEquals("—", SynneraFormatters.formatAmountInr(null as Double?))
        assertEquals("—", SynneraFormatters.formatAmountInr(null as Long?))
        assertEquals("—", SynneraFormatters.formatAmountInr(null as BigDecimal?))
        assertEquals("—", SynneraFormatters.formatAmountInr(Double.NaN))
        assertEquals("—", SynneraFormatters.formatAmountInr(Double.POSITIVE_INFINITY))
        assertEquals("—", SynneraFormatters.formatAmountInr(Double.NEGATIVE_INFINITY))
    }

    @Test
    fun formatNumberHandlesIndianGroupingAndOptionalDecimals() {
        assertEquals("0", SynneraFormatters.formatNumber(0L))
        assertEquals("1", SynneraFormatters.formatNumber(1L))
        assertEquals("999", SynneraFormatters.formatNumber(999L))
        assertEquals("1,000", SynneraFormatters.formatNumber(1000L))
        assertEquals("1,00,000", SynneraFormatters.formatNumber(100000L))
        assertEquals("12,34,567", SynneraFormatters.formatNumber(1234567L))
        assertEquals("12,34,567.89", SynneraFormatters.formatNumber(1234567.89))
        assertEquals("12,34,567.5", SynneraFormatters.formatNumber(1234567.5))
        assertEquals("12,34,567", SynneraFormatters.formatNumber(1234567.0))
        assertEquals("-12,34,567.89", SynneraFormatters.formatNumber(BigDecimal("-1234567.89")))
        assertEquals("—", SynneraFormatters.formatNumber(null as Double?))
        assertEquals("—", SynneraFormatters.formatNumber(Double.NaN))
    }

    @Test
    fun formatDateAndDateTimeHandleIstMidnightNoonAmPmAndYearBoundaries() {
        // 12 Dec 2026, 04:39 pm IST = 2026-12-12T11:09:00Z
        val sample = Instant.parse("2026-12-12T11:09:00Z")
        assertEquals("12 Dec 2026", SynneraFormatters.formatDate(sample))
        assertEquals("12 Dec 2026, 04:39 pm", SynneraFormatters.formatDateTime(sample))
        assertEquals("12 Dec 2026", SynneraFormatters.formatDate(sample.toEpochMilli()))
        assertEquals("12 Dec 2026, 04:39 pm", SynneraFormatters.formatDateTime(sample.toEpochMilli()))

        // Midnight boundary in IST: 2026-01-01 00:00 IST = 2025-12-31T18:30:00Z
        val jan1MidnightIst = Instant.parse("2025-12-31T18:30:00Z")
        assertEquals("01 Jan 2026", SynneraFormatters.formatDate(jan1MidnightIst, ist))
        assertEquals("01 Jan 2026, 12:00 am", SynneraFormatters.formatDateTime(jan1MidnightIst, ist))
        // Same instant in UTC is still 31 Dec 2025, 06:30 pm
        assertEquals("31 Dec 2025", SynneraFormatters.formatDate(jan1MidnightIst, utc))
        assertEquals("31 Dec 2025, 06:30 pm", SynneraFormatters.formatDateTime(jan1MidnightIst, utc))

        // 1 minute before midnight IST on 31 Dec 2026: 2026-12-31 23:59 IST = 2026-12-31T18:29:00Z
        val dec31BeforeMidnightIst = Instant.parse("2026-12-31T18:29:00Z")
        assertEquals("31 Dec 2026", SynneraFormatters.formatDate(dec31BeforeMidnightIst, ist))
        assertEquals("31 Dec 2026, 11:59 pm", SynneraFormatters.formatDateTime(dec31BeforeMidnightIst, ist))

        // Noon boundary in IST: 2026-06-05 12:00 IST = 2026-06-05T06:30:00Z
        val noonIst = Instant.parse("2026-06-05T06:30:00Z")
        assertEquals("05 Jun 2026, 12:00 pm", SynneraFormatters.formatDateTime(noonIst, ist))

        // 11:59 am IST = 2026-06-05T06:29:00Z
        val beforeNoonIst = Instant.parse("2026-06-05T06:29:00Z")
        assertEquals("05 Jun 2026, 11:59 am", SynneraFormatters.formatDateTime(beforeNoonIst, ist))

        // 12:05 am IST = 2026-06-04T18:35:00Z
        val afterMidnightIst = Instant.parse("2026-06-04T18:35:00Z")
        assertEquals("05 Jun 2026, 12:05 am", SynneraFormatters.formatDateTime(afterMidnightIst, ist))

        // Null / invalid dates
        assertEquals("—", SynneraFormatters.formatDate(null as Instant?))
        assertEquals("—", SynneraFormatters.formatDate(null as Long?))
        assertEquals("—", SynneraFormatters.formatDateTime(null as Instant?))
        assertEquals("—", SynneraFormatters.formatDateTime(null as Long?))
    }
}
