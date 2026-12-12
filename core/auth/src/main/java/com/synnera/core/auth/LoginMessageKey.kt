package com.synnera.core.auth

/**
 * Field-level validation error keys shown directly beneath the email or password input.
 */
enum class LoginFieldError {
    EMAIL_REQUIRED,
    EMAIL_INVALID,
    PASSWORD_REQUIRED,
    EMAIL_REQUIRED_FOR_RESET,
}

/**
 * Screen-level status and error message keys resolved via localized string resources.
 */
enum class LoginMessageKey {
    INVALID_CREDENTIALS,
    USER_DISABLED,
    NETWORK_ERROR,
    TOO_MANY_REQUESTS,
    UNKNOWN_ERROR,
    PASSWORD_RESET_SENT,
}
