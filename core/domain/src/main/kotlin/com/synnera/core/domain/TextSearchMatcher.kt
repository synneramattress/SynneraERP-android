package com.synnera.core.domain

import java.util.Locale

/**
 * Pure-Kotlin multi-word AND text search matcher supporting English, Hindi, and Gujarati.
 *
 * Behaviour:
 * - Case-insensitive
 * - Trims leading/trailing whitespace and collapses repeated spaces
 * - Splits query into words and requires ALL words to appear (AND semantics)
 * - Empty or blank query matches every item
 */
object TextSearchMatcher {

    private val WHITESPACE_REGEX = Regex("\\s+")

    fun tokenize(query: String?): List<String> {
        val trimmed = query?.trim().orEmpty()
        if (trimmed.isEmpty()) return emptyList()
        return trimmed
            .lowercase(Locale.ROOT)
            .split(WHITESPACE_REGEX)
            .filter { it.isNotEmpty() }
    }

    fun matches(query: String?, text: String?): Boolean {
        val tokens = tokenize(query)
        if (tokens.isEmpty()) return true
        val normalizedText = text?.lowercase(Locale.ROOT).orEmpty()
        if (normalizedText.isEmpty()) return false
        return tokens.all { token -> normalizedText.contains(token) }
    }

    fun matchesAnyFields(query: String?, fields: Iterable<String?>): Boolean {
        val tokens = tokenize(query)
        if (tokens.isEmpty()) return true
        val combined = fields
            .asSequence()
            .filterNotNull()
            .filter { it.isNotBlank() }
            .joinToString(separator = " ")
            .lowercase(Locale.ROOT)
        if (combined.isEmpty()) return false
        return tokens.all { token -> combined.contains(token) }
    }

    fun <T> filterList(
        items: List<T>,
        query: String?,
        textSelector: (T) -> String?,
    ): List<T> {
        val tokens = tokenize(query)
        if (tokens.isEmpty()) return items
        return items.filter { item ->
            val normalizedText = textSelector(item)?.lowercase(Locale.ROOT).orEmpty()
            normalizedText.isNotEmpty() && tokens.all { token -> normalizedText.contains(token) }
        }
    }
}
