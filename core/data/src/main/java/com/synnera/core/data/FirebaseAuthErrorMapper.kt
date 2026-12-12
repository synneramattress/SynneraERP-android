package com.synnera.core.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.synnera.core.domain.AuthError
import java.io.IOException

/**
 * Maps Firebase Authentication exceptions to typed domain AuthError values.
 *
 * Raw Firebase messages are never forwarded to the UI or logged.
 */
object FirebaseAuthErrorMapper {

    fun map(throwable: Throwable?): AuthError {
        if (throwable == null) return AuthError.Unknown

        return when (throwable) {
            is FirebaseNetworkException -> AuthError.Network
            is FirebaseTooManyRequestsException -> AuthError.TooManyRequests
            is FirebaseAuthInvalidCredentialsException -> AuthError.InvalidCredentials
            is FirebaseAuthInvalidUserException -> mapInvalidUserErrorCode(throwable.errorCode)
            is FirebaseAuthException -> mapFirebaseAuthErrorCode(throwable.errorCode)
            is IOException -> AuthError.Network
            else -> {
                val cause = throwable.cause
                if (cause != null && cause !== throwable) {
                    map(cause)
                } else {
                    AuthError.Unknown
                }
            }
        }
    }

    private fun mapInvalidUserErrorCode(errorCode: String?): AuthError = when (errorCode) {
        "ERROR_USER_DISABLED" -> AuthError.UserDisabled
        "ERROR_USER_NOT_FOUND",
        "ERROR_USER_TOKEN_EXPIRED",
        "ERROR_INVALID_USER_TOKEN",
        -> AuthError.InvalidCredentials
        else -> AuthError.InvalidCredentials
    }

    private fun mapFirebaseAuthErrorCode(errorCode: String?): AuthError = when (errorCode) {
        "ERROR_INVALID_CREDENTIAL",
        "INVALID_LOGIN_CREDENTIALS",
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND",
        "ERROR_INVALID_EMAIL",
        -> AuthError.InvalidCredentials

        "ERROR_USER_DISABLED" -> AuthError.UserDisabled
        "ERROR_TOO_MANY_REQUESTS" -> AuthError.TooManyRequests
        "ERROR_NETWORK_REQUEST_FAILED" -> AuthError.Network
        else -> AuthError.Unknown
    }
}
