package com.synnera.core.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synnera.core.domain.AuthEmailValidator
import com.synnera.core.domain.AuthError
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.toAuthError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shared ViewModel for email/password login across all four Synnera apps.
 *
 * Depends strictly on the AuthRepository domain contract — zero Firebase imports.
 * Never logs or persists user credentials.
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val onSignInSuccess: (com.synnera.core.domain.AuthUser) -> Unit = {},
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(signedInUser = authRepository.currentUser()),
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        if (_uiState.value.isBusy) return
        _uiState.update { state ->
            state.copy(
                email = newEmail,
                emailError = null,
                errorMessage = null,
                infoMessage = null,
            )
        }
    }

    fun onPasswordChange(newPassword: String) {
        if (_uiState.value.isBusy) return
        _uiState.update { state ->
            state.copy(
                password = newPassword,
                passwordError = null,
                errorMessage = null,
            )
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isBusy) return

        val trimmedEmail = current.email.trim()
        val rawPassword = current.password

        val emailError = when {
            trimmedEmail.isEmpty() -> LoginFieldError.EMAIL_REQUIRED
            !AuthEmailValidator.isValid(trimmedEmail) -> LoginFieldError.EMAIL_INVALID
            else -> null
        }
        val passwordError = if (rawPassword.isEmpty()) {
            LoginFieldError.PASSWORD_REQUIRED
        } else {
            null
        }

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    email = trimmedEmail,
                    emailError = emailError,
                    passwordError = passwordError,
                    errorMessage = null,
                    infoMessage = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                email = trimmedEmail,
                emailError = null,
                passwordError = null,
                errorMessage = null,
                infoMessage = null,
                isLoading = true,
            )
        }

        viewModelScope.launch {
            when (val result = authRepository.signIn(trimmedEmail, rawPassword)) {
                is SynneraResult.Success -> {
                    _uiState.update {
                        it.copy(
                            password = "",
                            isLoading = false,
                            errorMessage = null,
                            infoMessage = null,
                            signedInUser = result.data,
                        )
                    }
                    onSignInSuccess(result.data)
                }
                is SynneraResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.toAuthError().toMessageKey(),
                        )
                    }
                }
                is SynneraResult.Loading -> Unit
            }
        }
    }

    fun onForgotPasswordClick() {
        val current = _uiState.value
        if (current.isBusy) return

        val trimmedEmail = current.email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> LoginFieldError.EMAIL_REQUIRED_FOR_RESET
            !AuthEmailValidator.isValid(trimmedEmail) -> LoginFieldError.EMAIL_INVALID
            else -> null
        }

        if (emailError != null) {
            _uiState.update {
                it.copy(
                    email = trimmedEmail,
                    emailError = emailError,
                    errorMessage = null,
                    infoMessage = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                email = trimmedEmail,
                emailError = null,
                passwordError = null,
                errorMessage = null,
                infoMessage = null,
                isSendingReset = true,
            )
        }

        viewModelScope.launch {
            when (val result = authRepository.sendPasswordReset(trimmedEmail)) {
                is SynneraResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSendingReset = false,
                            infoMessage = LoginMessageKey.PASSWORD_RESET_SENT,
                        )
                    }
                }
                is SynneraResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSendingReset = false,
                            errorMessage = result.toAuthError().toMessageKey(),
                        )
                    }
                }
                is SynneraResult.Loading -> Unit
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.value = LoginUiState(signedInUser = null)
    }

    fun clearSessionState() {
        _uiState.value = LoginUiState(signedInUser = null)
    }

    private fun AuthError.toMessageKey(): LoginMessageKey = when (this) {
        AuthError.InvalidCredentials -> LoginMessageKey.INVALID_CREDENTIALS
        AuthError.UserDisabled -> LoginMessageKey.USER_DISABLED
        AuthError.Network -> LoginMessageKey.NETWORK_ERROR
        AuthError.TooManyRequests -> LoginMessageKey.TOO_MANY_REQUESTS
        AuthError.Unknown -> LoginMessageKey.UNKNOWN_ERROR
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            onSignInSuccess: (com.synnera.core.domain.AuthUser) -> Unit = {},
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return LoginViewModel(authRepository, onSignInSuccess) as T
                }
            }
    }
}
