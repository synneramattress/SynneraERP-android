package com.synnera.core.auth

import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraClock
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserProfileRepository
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.toSynneraError
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {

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
    fun noSignedInUserStartsSignedOutWithoutLoadingProfile() = runTest {
        val authRepo = FakeAuthRepository(initialUser = null)
        val profileRepo = FakeUserProfileRepository()

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
        assertEquals(0, profileRepo.loadCalls)
    }

    @Test
    fun partyProfileResolvesToReady() = runTest {
        val user = AuthUser("uid-party", "party@synnera.in")
        val profile = sampleProfile("uid-party", UserRole.PARTY)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(profile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun inactivePartyAccountBlocksAndSignsOut() = runTest {
        val user = AuthUser("uid-inactive", "party@synnera.in")
        val inactiveProfile = sampleProfile("uid-inactive", UserRole.PARTY, status = AccountStatus.INACTIVE)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(inactiveProfile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertEquals(
            SessionUiState.Blocked(SessionBlockReason.ACCOUNT_INACTIVE, blockedRole = UserRole.PARTY),
            viewModel.uiState.value,
        )
        assertEquals(1, authRepo.signOutCalls)
        assertNull(authRepo.currentUser())
    }

    @Test
    fun inactiveAdminAccountIsStillAllowedInAdminApp() = runTest {
        val user = AuthUser("uid-admin", "admin@synnera.in")
        val inactiveAdmin = sampleProfile("uid-admin", UserRole.ADMIN, status = AccountStatus.INACTIVE)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(inactiveAdmin) }

        val viewModel = SessionViewModel(SynneraAppType.ADMIN, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertReady(SynneraAppType.ADMIN, inactiveAdmin, viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun adminProfileInPartyAppBlocksWrongAppAndSignsOut() = runTest {
        val user = AuthUser("uid-admin", "admin@synnera.in")
        val adminProfile = sampleProfile("uid-admin", UserRole.ADMIN)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(adminProfile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertEquals(SessionUiState.Blocked(SessionBlockReason.WRONG_APP), viewModel.uiState.value)
        assertEquals(1, authRepo.signOutCalls)
        assertNull(authRepo.currentUser())

        viewModel.dismissBlockedAndReturnToLogin()
        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
    }

    @Test
    fun accessDenialProfileErrorsBlockAndAutoSignOut() = runTest {
        val cases = listOf(
            ProfileError.NotProvisioned to SessionBlockReason.NOT_PROVISIONED,
            ProfileError.UnrecognizedRole to SessionBlockReason.UNRECOGNIZED_ROLE,
            ProfileError.PermissionDenied to SessionBlockReason.PERMISSION_DENIED,
        )

        for ((profileError, expectedReason) in cases) {
            val user = AuthUser("uid-err", "user@synnera.in")
            val authRepo = FakeAuthRepository(initialUser = user)
            val profileRepo = FakeUserProfileRepository { profileError.toSynneraError() }

            val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
            advanceUntilIdle()

            assertEquals("Failed for $profileError", SessionUiState.Blocked(expectedReason), viewModel.uiState.value)
            assertEquals("Expected auto sign-out for $profileError", 1, authRepo.signOutCalls)
        }
    }

    @Test
    fun networkErrorDoesNotAutoSignOutAndRetrySucceeds() = runTest {
        val user = AuthUser("uid-net", "party@synnera.in")
        val profile = sampleProfile("uid-net", UserRole.PARTY)
        val authRepo = FakeAuthRepository(initialUser = user)
        var shouldFail = true
        val profileRepo = FakeUserProfileRepository {
            if (shouldFail) {
                ProfileError.Network.toSynneraError()
            } else {
                SynneraResult.Success(profile)
            }
        }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertEquals(SessionUiState.Blocked(SessionBlockReason.NETWORK), viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)

        shouldFail = false
        viewModel.retry()
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)
        assertEquals(2, profileRepo.loadCalls)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun unknownErrorDoesNotAutoSignOutAndManualSignOutClearsSession() = runTest {
        val user = AuthUser("uid-unk", "party@synnera.in")
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { ProfileError.Unknown.toSynneraError() }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        advanceUntilIdle()

        assertEquals(SessionUiState.Blocked(SessionBlockReason.UNKNOWN), viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)

        viewModel.signOut()
        assertEquals(1, authRepo.signOutCalls)
        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
    }

    @Test
    fun lateProfileResultAfterSignOutIsIgnored() = runTest {
        val user = AuthUser("uid-late", "party@synnera.in")
        val profile = sampleProfile("uid-late", UserRole.PARTY)
        val gate = CompletableDeferred<SynneraResult<UserProfile>>()
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { gate.await() }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, FakeClock())
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)

        viewModel.signOut()
        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)

        gate.complete(SynneraResult.Success(profile))
        advanceUntilIdle()

        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
        assertEquals(1, authRepo.signOutCalls)
    }

    @Test
    fun foregroundReturnUnderTenMinutesDoesNothing() = runTest {
        val clock = FakeClock(initialMs = 1_000L)
        val user = AuthUser("uid-party", "party@synnera.in")
        val profile = sampleProfile("uid-party", UserRole.PARTY)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(profile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, clock)
        advanceUntilIdle()
        assertEquals(1, profileRepo.loadCalls)

        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS - 1L)
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertEquals(1, profileRepo.loadCalls)
        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)
    }

    @Test
    fun foregroundReturnAtTenMinutesSilentlyRechecksAndBlocksIfInactive() = runTest {
        val clock = FakeClock(initialMs = 5_000L)
        val user = AuthUser("uid-party", "party@synnera.in")
        val activeProfile = sampleProfile("uid-party", UserRole.PARTY, status = AccountStatus.ACTIVE)
        val inactiveProfile = sampleProfile("uid-party", UserRole.PARTY, status = AccountStatus.INACTIVE)
        val authRepo = FakeAuthRepository(initialUser = user)
        var currentProfile = activeProfile
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(currentProfile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, clock)
        advanceUntilIdle()
        assertReady(SynneraAppType.PARTY, activeProfile, viewModel.uiState.value)

        currentProfile = inactiveProfile
        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS)
        viewModel.onAppForegrounded()

        // Must stay on Ready screen silently (no Loading flash) until server responds
        assertReady(SynneraAppType.PARTY, activeProfile, viewModel.uiState.value)

        advanceUntilIdle()

        assertEquals(2, profileRepo.loadCalls)
        assertEquals(
            SessionUiState.Blocked(SessionBlockReason.ACCOUNT_INACTIVE, blockedRole = UserRole.PARTY),
            viewModel.uiState.value,
        )
        assertEquals(1, authRepo.signOutCalls)
    }

    @Test
    fun silentRecheckNetworkErrorKeepsUserOnCurrentScreen() = runTest {
        val clock = FakeClock(initialMs = 10_000L)
        val user = AuthUser("uid-party", "party@synnera.in")
        val profile = sampleProfile("uid-party", UserRole.PARTY)
        val authRepo = FakeAuthRepository(initialUser = user)
        var returnNetworkError = false
        val profileRepo = FakeUserProfileRepository {
            if (returnNetworkError) ProfileError.Network.toSynneraError()
            else SynneraResult.Success(profile)
        }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, clock)
        advanceUntilIdle()
        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)

        returnNetworkError = true
        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS + 5_000L)
        viewModel.onAppForegrounded()
        advanceUntilIdle()

        assertEquals(2, profileRepo.loadCalls)
        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun onlyOneSilentRecheckRunsAtATime() = runTest {
        val clock = FakeClock(initialMs = 1_000L)
        val user = AuthUser("uid-party", "party@synnera.in")
        val profile = sampleProfile("uid-party", UserRole.PARTY)
        val authRepo = FakeAuthRepository(initialUser = user)
        val recheckGate = CompletableDeferred<SynneraResult<UserProfile>>()
        var callIndex = 0
        val profileRepo = FakeUserProfileRepository {
            callIndex++
            if (callIndex == 1) SynneraResult.Success(profile) else recheckGate.await()
        }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, clock)
        advanceUntilIdle()
        assertEquals(1, profileRepo.loadCalls)

        // First foreground return after 10 min starts silent recheck
        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS)
        viewModel.onAppForegrounded()

        // Second background/foreground return while first recheck is still active must NOT launch a second call
        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS)
        viewModel.onAppForegrounded()

        recheckGate.complete(SynneraResult.Success(profile))
        advanceUntilIdle()

        assertEquals(2, profileRepo.loadCalls)
        assertReady(SynneraAppType.PARTY, profile, viewModel.uiState.value)
    }

    @Test
    fun lateSilentRecheckResultAfterSignOutIsIgnored() = runTest {
        val clock = FakeClock(initialMs = 1_000L)
        val user = AuthUser("uid-party", "party@synnera.in")
        val profile = sampleProfile("uid-party", UserRole.PARTY)
        val inactiveProfile = sampleProfile("uid-party", UserRole.PARTY, status = AccountStatus.INACTIVE)
        val authRepo = FakeAuthRepository(initialUser = user)
        val recheckGate = CompletableDeferred<SynneraResult<UserProfile>>()
        var callIndex = 0
        val profileRepo = FakeUserProfileRepository {
            callIndex++
            if (callIndex == 1) SynneraResult.Success(profile) else recheckGate.await()
        }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo, clock)
        advanceUntilIdle()

        viewModel.onAppBackgrounded()
        clock.advanceBy(SessionViewModel.DEFAULT_RECHECK_INTERVAL_MS)
        viewModel.onAppForegrounded()

        // User signs out while silent recheck is in flight
        viewModel.signOut()
        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)

        // Late inactive result arrives — must be ignored cleanly
        recheckGate.complete(SynneraResult.Success(inactiveProfile))
        advanceUntilIdle()

        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
        assertEquals(1, authRepo.signOutCalls)
    }

    private fun assertReady(
        expectedAppType: SynneraAppType,
        expectedProfile: UserProfile,
        actual: SessionUiState,
    ) {
        assertTrue("Expected SessionUiState.Ready but was $actual", actual is SessionUiState.Ready)
        val ready = actual as SessionUiState.Ready
        assertEquals(expectedAppType, ready.access.appType)
        assertEquals(expectedProfile, ready.profile)
        assertEquals(expectedProfile.role, ready.role)
    }

    private fun sampleProfile(
        uid: String,
        role: UserRole,
        status: AccountStatus? = AccountStatus.ACTIVE,
    ) = UserProfile(
        uid = uid,
        email = "user@synnera.in",
        name = "Test Person",
        role = role,
        status = status,
        phone = null,
        company = "Synnera Dealer",
    )

    private class FakeClock(initialMs: Long = 0L) : SynneraClock {
        private var currentMs: Long = initialMs

        override fun elapsedMillis(): Long = currentMs

        fun advanceBy(deltaMs: Long) {
            currentMs += deltaMs
        }
    }

    private class FakeAuthRepository(
        initialUser: AuthUser?,
    ) : AuthRepository {
        private var current: AuthUser? = initialUser
        var signOutCalls: Int = 0

        override suspend fun signIn(email: String, password: String): SynneraResult<AuthUser> =
            SynneraResult.Success(AuthUser("uid-1", email))

        override suspend fun sendPasswordReset(email: String): SynneraResult<Unit> =
            SynneraResult.Success(Unit)

        override fun currentUser(): AuthUser? = current

        override fun signOut() {
            signOutCalls++
            current = null
        }
    }

    private class FakeUserProfileRepository(
        private val loader: suspend (String) -> SynneraResult<UserProfile> = {
            ProfileError.NotProvisioned.toSynneraError()
        },
    ) : UserProfileRepository {
        var loadCalls: Int = 0

        override suspend fun loadProfile(uid: String): SynneraResult<UserProfile> {
            loadCalls++
            return loader(uid)
        }
    }
}
