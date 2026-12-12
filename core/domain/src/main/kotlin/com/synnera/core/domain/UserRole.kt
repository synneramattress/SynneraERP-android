package com.synnera.core.domain

/**
 * Recognised Synnera ERP user roles, matching the existing PWA's users/{uid}.role values.
 */
enum class UserRole {
    ADMIN,
    PARTY,
    SALESPERSON,
    EMPLOYEE,
    ;

    companion object {
        fun parse(raw: String?): UserRole? = when (raw?.trim()?.lowercase()) {
            "admin" -> ADMIN
            "party" -> PARTY
            "salesperson" -> SALESPERSON
            "employee" -> EMPLOYEE
            else -> null
        }
    }
}
