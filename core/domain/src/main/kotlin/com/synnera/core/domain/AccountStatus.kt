package com.synnera.core.domain

/**
 * Account status stored in users/{uid}.status.
 *
 * Parsed and kept on UserProfile now; blocking INACTIVE accounts is handled in Part 2.4.
 */
enum class AccountStatus {
    ACTIVE,
    INACTIVE,
    ;

    companion object {
        fun parse(raw: String?): AccountStatus? = when (raw?.trim()?.uppercase()) {
            "ACTIVE" -> ACTIVE
            "INACTIVE" -> INACTIVE
            else -> null
        }
    }
}
