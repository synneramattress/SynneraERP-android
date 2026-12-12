package com.synnera.core.auth

import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.VerifiedSessionAccess

/**
 * Reason a signed-in user cannot enter the app yet.
 *
 * When allowsRetry is false, the user has already been signed out fail-safely.
 * When allowsRetry is true (network/transient errors), the user stays signed in so Retry works.
 */
enum class SessionBlockReason(val allowsRetry: Boolean) {
    NOT_PROVISIONED(allowsRetry = false),
    UNRECOGNIZED_ROLE(allowsRetry = false),
    WRONG_APP(allowsRetry = false),
    ACCOUNT_INACTIVE(allowsRetry = false),
    PERMISSION_DENIED(allowsRetry = false),
    NETWORK(allowsRetry = true),
    UNKNOWN(allowsRetry = true),
}

/**
 * One-way session resolution state shared across all four Synnera apps.
 *
 * [Ready] is the sole source of a verified session for feature screens and can only be
 * constructed with a [VerifiedSessionAccess] produced by AccessGuard.
 */
sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object SignedOut : SessionUiState
    data class Ready(val access: VerifiedSessionAccess) : SessionUiState {
        val profile: UserProfile get() = access.profile
        val role: UserRole get() = access.role
    }
    data class Blocked(
        val reason: SessionBlockReason,
        val blockedRole: UserRole? = null,
    ) : SessionUiState
}
