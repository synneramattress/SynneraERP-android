package com.synnera.core.domain

/**
 * Pure-Kotlin user profile loaded from users/{uid}.
 */
data class UserProfile(
    val uid: String,
    val email: String?,
    val name: String?,
    val role: UserRole,
    val status: AccountStatus?,
    val phone: String?,
    val company: String?,
    val compensationType: String = DEFAULT_COMPENSATION_TYPE,
) {
    companion object {
        const val DEFAULT_COMPENSATION_TYPE: String = "REGULAR_SALARY"
    }
}
