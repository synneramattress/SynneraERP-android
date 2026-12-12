package com.synnera.core.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Deterministic, locale-independent formatters matching the Synnera PWA conventions:
 *
 * - Dates: "12 Dec 2026" (2-digit day, short English month, 4-digit year, Latin digits).
 * - Date & time: "12 Dec 2026, 04:39 pm" (12-hour clock with lowercase am/pm, Latin digits).
 * - Money (INR): ₹ with Indian digit grouping (₹1,23,456 / ₹1,23,456.50 / -₹1,23,456),
 *   no decimals when whole, 2 decimals when fractional, leading minus for negatives.
 * - Plain numbers: Indian digit grouping (12,34,567) with optional decimals.
 * - Empty, null, NaN, infinite, or unreadable values display "—".
 *
 * Grouping and month/meridiem names are computed directly without relying on JVM/Android
 * locale data so output is identical across every device, OS version, and app language.
 */
object SynneraFormatters {

    const val EM_DASH: String = "\u2014"
    const val RUPEE_SYMBOL: String = "\u20B9"

    val DEFAULT_ZONE_ID: ZoneId = ZoneId.of("Asia/Kolkata")

    private val SHORT_MONTHS = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    fun formatDate(
        instant: Instant?,
        zoneId: ZoneId = DEFAULT_ZONE_ID,
    ): String {
        if (instant == null) return EM_DASH
        return try {
            val zdt = ZonedDateTime.ofInstant(instant, zoneId)
            formatDateParts(zdt)
        } catch (_: Exception) {
            EM_DASH
        }
    }

    fun formatDate(
        epochMillis: Long?,
        zoneId: ZoneId = DEFAULT_ZONE_ID,
    ): String {
        if (epochMillis == null) return EM_DASH
        return try {
            formatDate(Instant.ofEpochMilli(epochMillis), zoneId)
        } catch (_: Exception) {
            EM_DASH
        }
    }

    fun formatDateTime(
        instant: Instant?,
        zoneId: ZoneId = DEFAULT_ZONE_ID,
    ): String {
        if (instant == null) return EM_DASH
        return try {
            val zdt = ZonedDateTime.ofInstant(instant, zoneId)
            val datePart = formatDateParts(zdt)
            val hour24 = zdt.hour
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val period = if (hour24 < 12) "am" else "pm"
            "$datePart, ${twoDigits(hour12)}:${twoDigits(zdt.minute)} $period"
        } catch (_: Exception) {
            EM_DASH
        }
    }

    fun formatDateTime(
        epochMillis: Long?,
        zoneId: ZoneId = DEFAULT_ZONE_ID,
    ): String {
        if (epochMillis == null) return EM_DASH
        return try {
            formatDateTime(Instant.ofEpochMilli(epochMillis), zoneId)
        } catch (_: Exception) {
            EM_DASH
        }
    }

    fun formatAmountInr(amount: BigDecimal?): String {
        if (amount == null) return EM_DASH
        val scaled = amount.setScale(2, RoundingMode.HALF_UP)
        if (scaled.compareTo(BigDecimal.ZERO) == 0) {
            return "${RUPEE_SYMBOL}0"
        }
        val isNegative = scaled.signum() < 0
        val absolute = scaled.abs()
        val plain = absolute.toPlainString()
        val dotIndex = plain.indexOf('.')
        val integerPart = if (dotIndex >= 0) plain.substring(0, dotIndex) else plain
        val fractionalPart = if (dotIndex >= 0) plain.substring(dotIndex + 1) else "00"

        val groupedInteger = groupIndianDigits(integerPart)
        val formattedNumber = if (fractionalPart == "00") {
            groupedInteger
        } else {
            "$groupedInteger.$fractionalPart"
        }
        val signPrefix = if (isNegative) "-" else ""
        return "$signPrefix$RUPEE_SYMBOL$formattedNumber"
    }

    fun formatAmountInr(amount: Double?): String {
        if (amount == null || amount.isNaN() || amount.isInfinite()) return EM_DASH
        return formatAmountInr(BigDecimal.valueOf(amount))
    }

    fun formatAmountInr(amount: Long?): String {
        if (amount == null) return EM_DASH
        return formatAmountInr(BigDecimal.valueOf(amount))
    }

    fun formatNumber(
        value: BigDecimal?,
        maxDecimals: Int = 2,
    ): String {
        if (value == null) return EM_DASH
        val safeDecimals = maxDecimals.coerceAtLeast(0)
        val scaled = value.setScale(safeDecimals, RoundingMode.HALF_UP)
        if (scaled.compareTo(BigDecimal.ZERO) == 0) {
            return "0"
        }
        val isNegative = scaled.signum() < 0
        val absolute = scaled.abs().stripTrailingZeros()
        val plain = absolute.toPlainString()
        val dotIndex = plain.indexOf('.')
        val integerPart = if (dotIndex >= 0) plain.substring(0, dotIndex) else plain
        val fractionalPart = if (dotIndex >= 0) plain.substring(dotIndex + 1) else ""

        val groupedInteger = groupIndianDigits(integerPart)
        val signPrefix = if (isNegative) "-" else ""
        return if (fractionalPart.isEmpty()) {
            "$signPrefix$groupedInteger"
        } else {
            "$signPrefix$groupedInteger.$fractionalPart"
        }
    }

    fun formatNumber(
        value: Double?,
        maxDecimals: Int = 2,
    ): String {
        if (value == null || value.isNaN() || value.isInfinite()) return EM_DASH
        return formatNumber(BigDecimal.valueOf(value), maxDecimals = maxDecimals)
    }

    fun formatNumber(value: Long?): String {
        if (value == null) return EM_DASH
        return formatNumber(BigDecimal.valueOf(value), maxDecimals = 0)
    }

    internal fun groupIndianDigits(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.substring(digits.length - 3)
        val leading = digits.substring(0, digits.length - 3)

        val sb = StringBuilder(digits.length + digits.length / 2)
        val firstChunkLen = leading.length % 2
        var index = 0
        if (firstChunkLen > 0) {
            sb.append(leading, 0, firstChunkLen)
            index = firstChunkLen
        }
        while (index < leading.length) {
            if (sb.isNotEmpty()) sb.append(',')
            sb.append(leading, index, index + 2)
            index += 2
        }
        sb.append(',')
        sb.append(lastThree)
        return sb.toString()
    }

    private fun formatDateParts(zdt: ZonedDateTime): String {
        val monthShort = SHORT_MONTHS[zdt.monthValue - 1]
        return "${twoDigits(zdt.dayOfMonth)} $monthShort ${fourDigitYear(zdt.year)}"
    }

    private fun twoDigits(value: Int): String =
        if (value < 10) "0$value" else value.toString()

    private fun fourDigitYear(year: Int): String =
        year.toString().padStart(4, '0')
}
