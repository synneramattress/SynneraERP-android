package com.synnera.core.domain

/**
 * Typed authentication errors exposed by AuthRepository.
 *
 * Raw backend error strings are never surfaced to UI layers.
 */
sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object UserDisabled : AuthError
    data object Network : AuthError
    data object TooManyRequests : AuthError
    data object Unknown : AuthError
}

/**
 * Wrapper exception carrying a typed AuthError inside SynneraResult.Error.cause
 * without exposing raw Firebase messages or altering the shared SynneraResult contract.
 */
class AuthErrorException(val authError: AuthError) : Exception()

fun AuthError.toSynneraError(): SynneraResult.Error =
    SynneraResult.Error(cause = AuthErrorException(this))

fun SynneraResult.Error.toAuthError(): AuthError =
    (cause as? AuthErrorException)?.authError ?: AuthError.Unknown
