package com.synnera.core.data

import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.toProfileError
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FirestoreUserProfileRepositoryTest {

    @Test
    fun loadProfileAlwaysRequestsServerSource() = runBlocking {
        val recordedSources = mutableListOf<Source>()
        val repository = FirestoreUserProfileRepository(
            documentFetcher = UserProfileDocumentFetcher { _, source ->
                recordedSources += source
                FirestoreDocumentRead(
                    exists = true,
                    data = mapOf(
                        "role" to "party",
                        "status" to "ACTIVE",
                        "name" to "Party User",
                    ),
                )
            },
            fallbackEmailProvider = { "party@synnera.in" },
        )

        val result = repository.loadProfile("uid-1")

        assertEquals(listOf(Source.SERVER), recordedSources)
        assertTrue(result is SynneraResult.Success)
        val profile = (result as SynneraResult.Success).data
        assertEquals(UserRole.PARTY, profile.role)
        assertEquals(AccountStatus.ACTIVE, profile.status)
        assertEquals("party@synnera.in", profile.email)
    }

    @Test
    fun offlineServerFailureReturnsNetworkWithoutCacheFallback() = runBlocking {
        var fetchCalls = 0
        val repository = FirestoreUserProfileRepository(
            documentFetcher = UserProfileDocumentFetcher { _, source ->
                fetchCalls++
                assertEquals(Source.SERVER, source)
                throw FirebaseFirestoreException("offline", FirebaseFirestoreException.Code.UNAVAILABLE)
            },
        )

        val result = repository.loadProfile("uid-offline")

        assertEquals(1, fetchCalls)
        assertTrue(result is SynneraResult.Error)
        assertEquals(ProfileError.Network, (result as SynneraResult.Error).toProfileError())
    }

    @Test
    fun timeoutReturnsNetworkErrorWithoutCacheFallback() = runBlocking {
        var fetchCalls = 0
        val repository = FirestoreUserProfileRepository(
            documentFetcher = UserProfileDocumentFetcher { _, _ ->
                fetchCalls++
                delay(500L)
                FirestoreDocumentRead(exists = true, data = mapOf("role" to "party"))
            },
            timeoutMs = 10L,
        )

        val result = repository.loadProfile("uid-slow")

        assertEquals(1, fetchCalls)
        assertTrue(result is SynneraResult.Error)
        assertEquals(ProfileError.Network, (result as SynneraResult.Error).toProfileError())
    }

    @Test
    fun deletedOrDisabledAuthAccountMapsToPermissionDenied() = runBlocking {
        val repository = FirestoreUserProfileRepository(
            documentFetcher = UserProfileDocumentFetcher { _, _ ->
                throw FirebaseAuthInvalidUserException("ERROR_USER_DISABLED", "disabled")
            },
        )

        val result = repository.loadProfile("uid-disabled")

        assertTrue(result is SynneraResult.Error)
        assertEquals(ProfileError.PermissionDenied, (result as SynneraResult.Error).toProfileError())
    }

    @Test
    fun blankUidFailsSafeWithoutCallingServer() = runBlocking {
        var fetchCalls = 0
        val repository = FirestoreUserProfileRepository(
            documentFetcher = UserProfileDocumentFetcher { _, _ ->
                fetchCalls++
                FirestoreDocumentRead(exists = true, data = mapOf("role" to "party"))
            },
        )

        val result = repository.loadProfile("   ")

        assertEquals(0, fetchCalls)
        assertTrue(result is SynneraResult.Error)
        assertEquals(ProfileError.NotProvisioned, (result as SynneraResult.Error).toProfileError())
    }
}
