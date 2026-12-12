package com.synnera.core.domain

/**
 * Pure-Kotlin email format check used before contacting Firebase Auth.
 */
object AuthEmailValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValid(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty() || trimmed.contains("..")) return false
        val atIndex = trimmed.indexOf('@')
        if (atIndex <= 0 || atIndex != trimmed.lastIndexOf('@')) return false
        val domain = trimmed.substring(atIndex + 1)
        if (domain.startsWith('.') || domain.endsWith('.') || domain.startsWith('-') || domain.endsWith('-')) {
            return false
        }
        return EMAIL_REGEX.matches(trimmed)
    }
}
