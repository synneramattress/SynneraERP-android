package com.synnera.core.domain

/**
 * Pure-Kotlin representation of an authenticated Firebase user.
 */
data class AuthUser(
    val uid: String,
    val email: String?,
)
