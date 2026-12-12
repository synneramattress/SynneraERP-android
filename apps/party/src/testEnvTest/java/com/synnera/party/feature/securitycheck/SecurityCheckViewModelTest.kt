package com.synnera.party.feature.securitycheck

import com.synnera.core.domain.SecurityProbe
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeEvaluator
import com.synnera.core.domain.SecurityProbeExecution
import com.synnera.core.domain.SecurityProbeExpectation
import com.synnera.core.domain.SecurityProbeRepository
import com.synnera.core.domain.SecurityProbeResult
import com.synnera.core.domain.UserRole
import com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SecurityCheckViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun runsAllSevenPartyProbesOnInitAndReportsAllPassed() = runTest {
        val fakeRepo = FakeSecurityProbeRepository { probe ->
            val actual = when (probe.expected) {
                SecurityProbeExpectation.ALLOWED -> SecurityProbeActual.ALLOWED
                SecurityProbeExpectation.DENIED -> SecurityProbeActual.DENIED
            }
            SecurityProbeExecution(
                probe = probe,
                actual = actual,
                result = SecurityProbeEvaluator.evaluate(probe.expected, actual),
            )
        }

        val viewModel = SecurityCheckViewModel(
            uid = "party-uid-1",
            role = UserRole.PARTY,
            repository = fakeRepo,
        )
        assertTrue(viewModel.uiState.value.isRunning)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isRunning)
        assertEquals(7, state.totalCount)
        assertEquals(7, state.passedCount)
        assertEquals(0, state.attentionCount)
        assertTrue(state.allPassed)
        assertEquals(1, fakeRepo.runCalls)
    }

    @Test
    fun deniedProbeReturningAllowedReportsFailUnexpectedAllowedAndRunAgainRefreshes() = runTest {
        var leakSuppliers = true
        val fakeRepo = FakeSecurityProbeRepository { probe ->
            val actual = when {
                probe.id == "suppliers" && leakSuppliers -> SecurityProbeActual.ALLOWED
                probe.expected == SecurityProbeExpectation.ALLOWED -> SecurityProbeActual.ALLOWED
                else -> SecurityProbeActual.DENIED
            }
            SecurityProbeExecution(
                probe = probe,
                actual = actual,
                result = SecurityProbeEvaluator.evaluate(probe.expected, actual),
            )
        }

        val viewModel = SecurityCheckViewModel(
            uid = "party-uid-1",
            role = UserRole.PARTY,
            repository = fakeRepo,
        )
        advanceUntilIdle()

        val firstState = viewModel.uiState.value
        assertFalse(firstState.allPassed)
        assertEquals(1, firstState.attentionCount)
        val suppliersExecution = firstState.executions.first { it.probe.id == "suppliers" }
        assertEquals(SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED, suppliersExecution.result)

        leakSuppliers = false
        viewModel.runAgain()
        advanceUntilIdle()

        val refreshedState = viewModel.uiState.value
        assertEquals(2, fakeRepo.runCalls)
        assertTrue(refreshedState.allPassed)
        assertEquals(0, refreshedState.attentionCount)
    }

    private class FakeSecurityProbeRepository(
        private val evaluator: (SecurityProbe) -> SecurityProbeExecution,
    ) : SecurityProbeRepository {
        var runCalls: Int = 0

        override suspend fun runProbes(
            uid: String,
            probes: List<SecurityProbe>,
        ): List<SecurityProbeExecution> {
            runCalls++
            return probes.map(evaluator)
        }
    }
}
