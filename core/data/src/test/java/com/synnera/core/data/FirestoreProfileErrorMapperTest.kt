package com.synnera.core.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.synnera.core.domain.ProfileError
import java.io.IOException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FirestoreProfileErrorMapperTest {

    @Test
    fun permissionDeniedMapsToPermissionDenied() {
        val ex = FirebaseFirestoreException("denied", FirebaseFirestoreException.Code.PERMISSION_DENIED)
        assertEquals(ProfileError.PermissionDenied, FirestoreProfileErrorMapper.map(ex))
    }

    @Test
    fun unavailableAndDeadlineExceededMapToNetwork() {
        val unavailable = FirebaseFirestoreException("offline", FirebaseFirestoreException.Code.UNAVAILABLE)
        val deadline = FirebaseFirestoreException("slow", FirebaseFirestoreException.Code.DEADLINE_EXCEEDED)
        assertEquals(ProfileError.Network, FirestoreProfileErrorMapper.map(unavailable))
        assertEquals(ProfileError.Network, FirestoreProfileErrorMapper.map(deadline))
        assertEquals(ProfileError.Network, FirestoreProfileErrorMapper.map(FirebaseNetworkException("no net")))
        assertEquals(ProfileError.Network, FirestoreProfileErrorMapper.map(IOException("io")))
    }

    @Test
    fun timeoutExceptionMapsToNetwork() {
        var caught: TimeoutCancellationException? = null
        try {
            runBlocking {
                withTimeout(1L) {
                    kotlinx.coroutines.delay(1_000L)
                }
            }
        } catch (ex: TimeoutCancellationException) {
            caught = ex
        }
        assertEquals(ProfileError.Network, FirestoreProfileErrorMapper.map(caught))
    }

    @Test
    fun otherFirestoreAndGenericErrorsMapToUnknown() {
        val internal = FirebaseFirestoreException("internal", FirebaseFirestoreException.Code.INTERNAL)
        assertEquals(ProfileError.Unknown, FirestoreProfileErrorMapper.map(internal))
        assertEquals(ProfileError.Unknown, FirestoreProfileErrorMapper.map(IllegalStateException("boom")))
        assertEquals(ProfileError.Unknown, FirestoreProfileErrorMapper.map(null))
    }
}
