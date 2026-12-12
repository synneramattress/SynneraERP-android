package com.synnera.core.domain

/**
 * Pure-Kotlin monotonic clock abstraction for testable elapsed-time checks.
 */
fun interface SynneraClock {
    fun elapsedMillis(): Long
}
