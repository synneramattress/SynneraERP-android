package com.synnera.core.auth

import androidx.annotation.StringRes

@StringRes
fun LoginFieldError.toStringRes(): Int = when (this) {
    LoginFieldError.EMAIL_REQUIRED -> R.string.auth_error_email_required
    LoginFieldError.EMAIL_INVALID -> R.string.auth_error_email_invalid
    LoginFieldError.PASSWORD_REQUIRED -> R.string.auth_error_password_required
    LoginFieldError.EMAIL_REQUIRED_FOR_RESET -> R.string.auth_error_email_required_for_reset
}

@StringRes
fun LoginMessageKey.toStringRes(): Int = when (this) {
    LoginMessageKey.INVALID_CREDENTIALS -> R.string.auth_error_invalid_credentials
    LoginMessageKey.USER_DISABLED -> R.string.auth_error_user_disabled
    LoginMessageKey.NETWORK_ERROR -> R.string.auth_error_network
    LoginMessageKey.TOO_MANY_REQUESTS -> R.string.auth_error_too_many_requests
    LoginMessageKey.UNKNOWN_ERROR -> R.string.auth_error_unknown
    LoginMessageKey.PASSWORD_RESET_SENT -> R.string.auth_info_password_reset_sent
}
