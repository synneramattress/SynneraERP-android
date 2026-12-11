package com.synnera.core.utilities

import java.util.Locale
import kotlin.math.abs

/**
 * Shared formatting and sanitization helpers for Synnera ERP applications.
 * Pure, deterministic functions with zero backend or UI dependencies.
 */
object SynneraFormatters {

    /**
     * Formats an amount in Indian Rupees (INR) using deterministic Indian numbering
     * system grouping (e.g., ₹1,25,000.00) consistent across all Android API levels and JVMs.
     */
    fun formatInr(amount: Double, includeDecimals: Boolean = true): String {
        val isNegative = amount < 0
        val absolute = abs(amount)
        val formattedRaw = if (includeDecimals) {
            String.format(Locale.US, "%.2f", absolute)
        } else {
            String.format(Locale.US, "%.0f", absolute)
        }

        val parts = formattedRaw.split(".")
        val integerPart = parts[0]
        val fractionalPart = parts.getOrNull(1)

        val groupedInteger = formatIndianIntegerGrouping(integerPart)
        val prefix = if (isNegative) "-₹" else "₹"
        return if (fractionalPart != null) {
            "$prefix$groupedInteger.$fractionalPart"
        } else {
            "$prefix$groupedInteger"
        }
    }

    private fun formatIndianIntegerGrouping(digits: String): String {
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val groupedRemaining = remaining.reversed()
            .chunked(2)
            .joinToString(",")
            .reversed()
        return "$groupedRemaining,$lastThree"
    }

    /**
     * Collapses repeated whitespace and trims edges for clean user input handling.
     */
    fun normalizeWhitespace(input: String): String =
        input.trim().replace(Regex("\\s+"), " ")

    /**
     * Validates a 10-digit Indian mobile number (allowing optional +91 prefix or spaces).
     */
    fun isValidIndianMobile(rawInput: String): Boolean {
        val digits = rawInput.filter { it.isDigit() }
        val normalized = when {
            digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
            digits.length == 11 && digits.startsWith("0") -> digits.drop(1)
            else -> digits
        }
        return normalized.length == 10 && normalized.first() in '6'..'9'
    }
}
