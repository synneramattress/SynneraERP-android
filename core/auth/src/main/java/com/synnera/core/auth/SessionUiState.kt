package com.synnera.core.auth

import com.synnera.core.domain.UserProfile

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
    PERMISSION_DENIED(allowsRetry = false),
    NETWORK(allowsRetry = true),
    UNKNOWN(allowsRetry = true),
}

/**
 * One-way session resolution state shared across all four Synnera apps.
 */
sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object SignedOut : SessionUiState
    data class Ready(val profile: UserProfile) : SessionUiState
    data class Blocked(val reason: SessionBlockReason) : SessionUiState
}
