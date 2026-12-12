package com.synnera.core.auth

import com.synnera.core.domain.AuthError
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.SynneraResult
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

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
    fun initialStateReflectsPersistedSignedInUser() {
        val existingUser = AuthUser(uid = "u-1", email = "party@synnera.example")
        val fakeRepo = FakeAuthRepository(initialUser = existingUser)

        val viewModel = LoginViewModel(fakeRepo)

        assertEquals(existingUser, viewModel.uiState.value.signedInUser)
    }

    @Test
    fun emptyFieldsShowFieldErrorsWithoutCallingRepository() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(LoginFieldError.EMAIL_REQUIRED, state.emailError)
        assertEquals(LoginFieldError.PASSWORD_REQUIRED, state.passwordError)
        assertEquals(0, fakeRepo.signInCalls)
    }

    @Test
    fun invalidEmailFormatShowsFieldErrorWithoutCallingRepository() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onEmailChange("not-an-email")
        viewModel.onPasswordChange("secret123")
        viewModel.onLoginClick()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(LoginFieldError.EMAIL_INVALID, state.emailError)
        assertNull(state.passwordError)
        assertEquals(0, fakeRepo.signInCalls)
    }

    @Test
    fun loginTrimsEmailPreservesPasswordSpacesAndSignsIn() = runTest {
        val expectedUser = AuthUser(uid = "u-42", email = "dealer@synnera.example")
        val fakeRepo = FakeAuthRepository(
            signInHandler = { _, _ -> SynneraResult.Success(expectedUser) },
        )
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onEmailChange("  dealer@synnera.example  ")
        viewModel.onPasswordChange("  pass with spaces  ")
        viewModel.onLoginClick()
        advanceUntilIdle()

        assertEquals(1, fakeRepo.signInCalls)
        assertEquals("dealer@synnera.example", fakeRepo.lastSignInEmail)
        assertEquals("  pass with spaces  ", fakeRepo.lastSignInPassword)
        val state = viewModel.uiState.value
        assertEquals(expectedUser, state.signedInUser)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun eachAuthErrorMapsToExpectedMessageKey() = runTest {
        val cases = listOf(
            AuthError.InvalidCredentials to LoginMessageKey.INVALID_CREDENTIALS,
            AuthError.UserDisabled to LoginMessageKey.USER_DISABLED,
            AuthError.Network to LoginMessageKey.NETWORK_ERROR,
            AuthError.TooManyRequests to LoginMessageKey.TOO_MANY_REQUESTS,
            AuthError.Unknown to LoginMessageKey.UNKNOWN_ERROR,
        )

        for ((authError, expectedKey) in cases) {
            val fakeRepo = FakeAuthRepository(
                signInHandler = { _, _ -> authError.toSynneraError() },
            )
            val viewModel = LoginViewModel(fakeRepo)
            viewModel.onEmailChange("dealer@synnera.example")
            viewModel.onPasswordChange("password123")

            viewModel.onLoginClick()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("Failed for $authError", expectedKey, state.errorMessage)
            assertFalse(state.isLoading)
            assertNull(state.signedInUser)
        }
    }

    @Test
    fun loadingBlocksDoubleSubmit() = runTest {
        val gate = CompletableDeferred<SynneraResult<AuthUser>>()
        val fakeRepo = FakeAuthRepository(
            signInHandler = { _, _ -> gate.await() },
        )
        val viewModel = LoginViewModel(fakeRepo)
        viewModel.onEmailChange("dealer@synnera.example")
        viewModel.onPasswordChange("password123")

        viewModel.onLoginClick()
        assertTrue(viewModel.uiState.value.isLoading)

        // Second tap while loading must be ignored
        viewModel.onLoginClick()
        viewModel.onForgotPasswordClick()

        gate.complete(SynneraResult.Success(AuthUser("u-1", "dealer@synnera.example")))
        advanceUntilIdle()

        assertEquals(1, fakeRepo.signInCalls)
        assertEquals(0, fakeRepo.resetCalls)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun forgotPasswordWithEmptyEmailShowsRequiredForResetError() = runTest {
        val fakeRepo = FakeAuthRepository()
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onEmailChange("   ")
        viewModel.onForgotPasswordClick()
        advanceUntilIdle()

        assertEquals(LoginFieldError.EMAIL_REQUIRED_FOR_RESET, viewModel.uiState.value.emailError)
        assertEquals(0, fakeRepo.resetCalls)
    }

    @Test
    fun forgotPasswordSuccessShowsNeutralConfirmation() = runTest {
        val fakeRepo = FakeAuthRepository(
            resetHandler = { SynneraResult.Success(Unit) },
        )
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onEmailChange("  dealer@synnera.example  ")
        viewModel.onForgotPasswordClick()
        advanceUntilIdle()

        assertEquals(1, fakeRepo.resetCalls)
        assertEquals("dealer@synnera.example", fakeRepo.lastResetEmail)
        assertEquals(LoginMessageKey.PASSWORD_RESET_SENT, viewModel.uiState.value.infoMessage)
        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSendingReset)
    }

    @Test
    fun forgotPasswordFailureMapsAuthError() = runTest {
        val fakeRepo = FakeAuthRepository(
            resetHandler = { AuthError.Network.toSynneraError() },
        )
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.onEmailChange("dealer@synnera.example")
        viewModel.onForgotPasswordClick()
        advanceUntilIdle()

        assertEquals(LoginMessageKey.NETWORK_ERROR, viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.infoMessage)
        assertFalse(viewModel.uiState.value.isSendingReset)
    }

    @Test
    fun signOutClearsUserAndCallsRepository() {
        val existingUser = AuthUser(uid = "u-9", email = "dealer@synnera.example")
        val fakeRepo = FakeAuthRepository(initialUser = existingUser)
        val viewModel = LoginViewModel(fakeRepo)

        viewModel.signOut()

        assertEquals(1, fakeRepo.signOutCalls)
        assertNull(viewModel.uiState.value.signedInUser)
    }

    private class FakeAuthRepository(
        initialUser: AuthUser? = null,
        private val signInHandler: suspend (String, String) -> SynneraResult<AuthUser> = { email, _ ->
            SynneraResult.Success(AuthUser(uid = "uid-default", email = email))
        },
        private val resetHandler: suspend (String) -> SynneraResult<Unit> = {
            SynneraResult.Success(Unit)
        },
    ) : AuthRepository {
        private var current: AuthUser? = initialUser
        var signInCalls: Int = 0
        var resetCalls: Int = 0
        var signOutCalls: Int = 0
        var lastSignInEmail: String? = null
        var lastSignInPassword: String? = null
        var lastResetEmail: String? = null

        override suspend fun signIn(email: String, password: String): SynneraResult<AuthUser> {
            signInCalls++
            lastSignInEmail = email
            lastSignInPassword = password
            val result = signInHandler(email, password)
            if (result is SynneraResult.Success) {
                current = result.data
            }
            return result
        }

        override suspend fun sendPasswordReset(email: String): SynneraResult<Unit> {
            resetCalls++
            lastResetEmail = email
            return resetHandler(email)
        }

        override fun currentUser(): AuthUser? = current

        override fun signOut() {
            signOutCalls++
            current = null
        }
    }
}
