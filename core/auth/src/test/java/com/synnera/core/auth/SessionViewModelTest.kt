package com.synnera.core.auth

import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraAppType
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

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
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

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(SessionUiState.Ready(profile), viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun adminProfileInPartyAppBlocksWrongAppAndSignsOut() = runTest {
        val user = AuthUser("uid-admin", "admin@synnera.in")
        val adminProfile = sampleProfile("uid-admin", UserRole.ADMIN)
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { SynneraResult.Success(adminProfile) }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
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

            val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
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

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
        advanceUntilIdle()

        assertEquals(SessionUiState.Blocked(SessionBlockReason.NETWORK), viewModel.uiState.value)
        assertEquals(0, authRepo.signOutCalls)

        shouldFail = false
        viewModel.retry()
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(SessionUiState.Ready(profile), viewModel.uiState.value)
        assertEquals(2, profileRepo.loadCalls)
        assertEquals(0, authRepo.signOutCalls)
    }

    @Test
    fun unknownErrorDoesNotAutoSignOutAndManualSignOutClearsSession() = runTest {
        val user = AuthUser("uid-unk", "party@synnera.in")
        val authRepo = FakeAuthRepository(initialUser = user)
        val profileRepo = FakeUserProfileRepository { ProfileError.Unknown.toSynneraError() }

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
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

        val viewModel = SessionViewModel(SynneraAppType.PARTY, authRepo, profileRepo)
        assertEquals(SessionUiState.Loading, viewModel.uiState.value)

        // User signs out before profile load finishes
        viewModel.signOut()
        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)

        // Late response arrives after sign-out
        gate.complete(SynneraResult.Success(profile))
        advanceUntilIdle()

        assertEquals(SessionUiState.SignedOut, viewModel.uiState.value)
        assertEquals(1, authRepo.signOutCalls)
    }

    private fun sampleProfile(uid: String, role: UserRole) = UserProfile(
        uid = uid,
        email = "user@synnera.in",
        name = "Test Person",
        role = role,
        status = AccountStatus.ACTIVE,
        phone = null,
        company = "Synnera Dealer",
    )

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
