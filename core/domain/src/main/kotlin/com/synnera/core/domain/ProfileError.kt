package com.synnera.core.domain

/**
 * Typed errors when loading and validating the signed-in user's profile.
 */
sealed interface ProfileError {
    data object NotProvisioned : ProfileError
    data object UnrecognizedRole : ProfileError
    data object PermissionDenied : ProfileError
    data object Network : ProfileError
    data object Unknown : ProfileError
}

/**
 * Wrapper exception carrying a typed ProfileError inside SynneraResult.Error.cause
 * without exposing raw Firestore exception messages to UI layers.
 */
class ProfileErrorException(val profileError: ProfileError) : Exception()

fun ProfileError.toSynneraError(): SynneraResult.Error =
    SynneraResult.Error(cause = ProfileErrorException(this))

fun SynneraResult.Error.toProfileError(): ProfileError =
    (cause as? ProfileErrorException)?.profileError ?: ProfileError.Unknown
