package com.synnera.core.data

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.synnera.core.domain.AuthError
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FirebaseAuthErrorMapperTest {

    @Test
    fun invalidCredentialsExceptionMapsToInvalidCredentials() {
        val ex = FirebaseAuthInvalidCredentialsException("ERROR_WRONG_PASSWORD", "bad password")
        assertEquals(AuthError.InvalidCredentials, FirebaseAuthErrorMapper.map(ex))
    }

    @Test
    fun userNotFoundExceptionMapsToInvalidCredentials() {
        val ex = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "no user")
        assertEquals(AuthError.InvalidCredentials, FirebaseAuthErrorMapper.map(ex))
    }

    @Test
    fun userDisabledExceptionMapsToUserDisabled() {
        val ex = FirebaseAuthInvalidUserException("ERROR_USER_DISABLED", "disabled")
        assertEquals(AuthError.UserDisabled, FirebaseAuthErrorMapper.map(ex))
    }

    @Test
    fun networkExceptionMapsToNetwork() {
        val ex = FirebaseNetworkException("offline")
        assertEquals(AuthError.Network, FirebaseAuthErrorMapper.map(ex))
    }

    @Test
    fun tooManyRequestsExceptionMapsToTooManyRequests() {
        val ex = FirebaseTooManyRequestsException("throttled")
        assertEquals(AuthError.TooManyRequests, FirebaseAuthErrorMapper.map(ex))
    }

    @Test
    fun genericFirebaseAuthExceptionCodesMapCorrectly() {
        assertEquals(
            AuthError.InvalidCredentials,
            FirebaseAuthErrorMapper.map(FirebaseAuthException("INVALID_LOGIN_CREDENTIALS", "invalid")),
        )
        assertEquals(
            AuthError.UserDisabled,
            FirebaseAuthErrorMapper.map(FirebaseAuthException("ERROR_USER_DISABLED", "disabled")),
        )
        assertEquals(
            AuthError.TooManyRequests,
            FirebaseAuthErrorMapper.map(FirebaseAuthException("ERROR_TOO_MANY_REQUESTS", "many")),
        )
        assertEquals(
            AuthError.Network,
            FirebaseAuthErrorMapper.map(FirebaseAuthException("ERROR_NETWORK_REQUEST_FAILED", "net")),
        )
        assertEquals(
            AuthError.Unknown,
            FirebaseAuthErrorMapper.map(FirebaseAuthException("ERROR_INTERNAL_SOMETHING", "other")),
        )
    }

    @Test
    fun wrappedAndNonFirebaseExceptionsMapSafely() {
        val wrappedNetwork = RuntimeException("wrapper", FirebaseNetworkException("nested"))
        assertEquals(AuthError.Network, FirebaseAuthErrorMapper.map(wrappedNetwork))
        assertEquals(AuthError.Network, FirebaseAuthErrorMapper.map(IOException("socket closed")))
        assertEquals(AuthError.Unknown, FirebaseAuthErrorMapper.map(FirebaseException("generic")))
        assertEquals(AuthError.Unknown, FirebaseAuthErrorMapper.map(IllegalStateException("boom")))
        assertEquals(AuthError.Unknown, FirebaseAuthErrorMapper.map(null))
    }
}
