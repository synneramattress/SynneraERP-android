package com.synnera.core.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.synnera.core.domain.ProfileError
import java.io.IOException
import kotlinx.coroutines.TimeoutCancellationException

/**
 * Maps Firestore, Auth token-refresh, and network exceptions to typed domain ProfileError values.
 *
 * Raw Firebase/Firestore error strings are never surfaced to UI layers or logged.
 */
object FirestoreProfileErrorMapper {

    fun map(throwable: Throwable?): ProfileError {
        if (throwable == null) return ProfileError.Unknown

        return when (throwable) {
            is TimeoutCancellationException -> ProfileError.Network
            is FirebaseNetworkException -> ProfileError.Network
            is IOException -> ProfileError.Network
            is FirebaseAuthException -> ProfileError.PermissionDenied
            is FirebaseFirestoreException -> when (throwable.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED,
                FirebaseFirestoreException.Code.UNAUTHENTICATED,
                -> ProfileError.PermissionDenied

                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                -> ProfileError.Network

                else -> ProfileError.Unknown
            }
            else -> {
                val cause = throwable.cause
                if (cause != null && cause !== throwable) {
                    map(cause)
                } else {
                    ProfileError.Unknown
                }
            }
        }
    }
}
