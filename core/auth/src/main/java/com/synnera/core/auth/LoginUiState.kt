package com.synnera.core.auth

import com.synnera.core.domain.AuthUser

/**
 * Immutable one-way UI state for the shared Synnera login feature.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: LoginFieldError? = null,
    val passwordError: LoginFieldError? = null,
    val isLoading: Boolean = false,
    val isSendingReset: Boolean = false,
    val errorMessage: LoginMessageKey? = null,
    val infoMessage: LoginMessageKey? = null,
    val signedInUser: AuthUser? = null,
) {
    val isBusy: Boolean
        get() = isLoading || isSendingReset
}
