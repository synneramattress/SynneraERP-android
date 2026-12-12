package com.synnera.core.data

import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeCatalog
import com.synnera.core.domain.SecurityProbeResult
import com.synnera.core.domain.SecurityProbeTarget
import com.synnera.core.domain.UserRole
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
class FirestoreSecurityProbeRepositoryTest {

    @Test
    fun allPartyProbesUseServerSourceAndLimitOneAndPassWhenRulesMatch() = runBlocking {
        val probes = SecurityProbeCatalog.probesFor(UserRole.PARTY)
        val recordedSources = mutableListOf<Source>()
        val recordedLimits = mutableListOf<Long>()

        val repository = FirestoreSecurityProbeRepository(
            executor = SecurityProbeExecutor { _, target, source, limit ->
                recordedSources += source
                recordedLimits += limit
                when (target) {
                    SecurityProbeTarget.OwnUserDocument,
                    SecurityProbeTarget.CollectionRead("rateMaster"),
                    -> Unit // Allowed
                    else -> throw FirebaseFirestoreException(
                        "denied",
                        FirebaseFirestoreException.Code.PERMISSION_DENIED,
                    )
                }
            },
        )

        val results = repository.runProbes(uid = "party-uid-1", probes = probes)

        assertEquals(probes.size, results.size)
        assertTrue(recordedSources.all { it == Source.SERVER })
        assertTrue(recordedLimits.all { it == 1L })
        assertTrue(results.all { it.result == SecurityProbeResult.PASS })
    }

    @Test
    fun deniedProbeAllowedByServerReportsFailUnexpectedAllowed() = runBlocking {
        val suppliersProbe = SecurityProbeCatalog.probesFor(UserRole.PARTY)
            .first { it.id == "suppliers" }

        val repository = FirestoreSecurityProbeRepository(
            executor = SecurityProbeExecutor { _, _, _, _ ->
                // Server unexpectedly allows read
            },
        )

        val results = repository.runProbes(uid = "party-uid-1", probes = listOf(suppliersProbe))

        assertEquals(1, results.size)
        assertEquals(SecurityProbeActual.ALLOWED, results.first().actual)
        assertEquals(SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED, results.first().result)
    }

    @Test
    fun allowedProbeDeniedByServerReportsFailUnexpectedDenied() = runBlocking {
        val rateMasterProbe = SecurityProbeCatalog.probesFor(UserRole.PARTY)
            .first { it.id == "rate_master" }

        val repository = FirestoreSecurityProbeRepository(
            executor = SecurityProbeExecutor { _, _, _, _ ->
                throw FirebaseFirestoreException(
                    "denied",
                    FirebaseFirestoreException.Code.PERMISSION_DENIED,
                )
            },
        )

        val results = repository.runProbes(uid = "party-uid-1", probes = listOf(rateMasterProbe))

        assertEquals(1, results.size)
        assertEquals(SecurityProbeActual.DENIED, results.first().actual)
        assertEquals(SecurityProbeResult.FAIL_UNEXPECTED_DENIED, results.first().result)
    }

    @Test
    fun offlineAndTimeoutMapToErrorNetworkWhileOtherErrorsMapToErrorOther() = runBlocking {
        val probes = SecurityProbeCatalog.probesFor(UserRole.PARTY).take(3)
        var index = 0

        val repository = FirestoreSecurityProbeRepository(
            executor = SecurityProbeExecutor { _, _, _, _ ->
                when (index++) {
                    0 -> throw FirebaseFirestoreException(
                        "offline",
                        FirebaseFirestoreException.Code.UNAVAILABLE,
                    )
                    1 -> delay(500L)
                    else -> throw FirebaseFirestoreException(
                        "precondition",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION,
                    )
                }
            },
            timeoutMs = 10L,
        )

        val results = repository.runProbes(uid = "party-uid-1", probes = probes)

        assertEquals(SecurityProbeResult.ERROR_NETWORK, results[0].result)
        assertEquals(SecurityProbeResult.ERROR_NETWORK, results[1].result)
        assertEquals(SecurityProbeResult.ERROR_OTHER, results[2].result)
    }
}
