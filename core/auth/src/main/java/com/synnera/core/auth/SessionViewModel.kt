package com.synnera.core.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.RoleGate
import com.synnera.core.domain.RoleGateResult
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfileRepository
import com.synnera.core.domain.toProfileError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Resolves the signed-in user's profile and checks role access for a specific Synnera app.
 *
 * Depends strictly on domain interfaces (AuthRepository, UserProfileRepository) and RoleGate.
 * Fail-safe: never grants access when a profile is missing, unreadable, or does not match the app.
 * Ignores late responses arriving after sign-out or superseding requests.
 */
class SessionViewModel(
    private val appType: SynneraAppType,
    private val authRepository: AuthRepository,
    private val userProfileRepository: UserProfileRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.SignedOut)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var activeRequestId: Long = 0L
    private var loadJob: Job? = null

    init {
        val existingUser = authRepository.currentUser()
        if (existingUser != null) {
            resolveProfileFor(existingUser)
        } else {
            _uiState.value = SessionUiState.SignedOut
        }
    }

    fun onSignedIn(user: AuthUser) {
        resolveProfileFor(user)
    }

    fun retry() {
        val user = authRepository.currentUser()
        if (user != null) {
            resolveProfileFor(user)
        } else {
            _uiState.value = SessionUiState.SignedOut
        }
    }

    fun dismissBlockedAndReturnToLogin() {
        val current = _uiState.value
        if (current is SessionUiState.Blocked && current.reason.allowsRetry) {
            signOut()
            return
        }
        activeRequestId++
        loadJob?.cancel()
        loadJob = null
        _uiState.value = SessionUiState.SignedOut
    }

    fun signOut() {
        activeRequestId++
        loadJob?.cancel()
        loadJob = null
        authRepository.signOut()
        _uiState.value = SessionUiState.SignedOut
    }

    private fun resolveProfileFor(user: AuthUser) {
        loadJob?.cancel()
        val requestId = ++activeRequestId
        _uiState.value = SessionUiState.Loading

        loadJob = viewModelScope.launch {
            val result = userProfileRepository.loadProfile(user.uid)

            // Ignore late results if the user signed out or a newer request started while loading
            if (requestId != activeRequestId || authRepository.currentUser()?.uid != user.uid) {
                return@launch
            }

            when (result) {
                is SynneraResult.Success -> {
                    val profile = result.data
                    when (RoleGate.evaluate(appType, profile)) {
                        RoleGateResult.Allowed -> {
                            _uiState.value = SessionUiState.Ready(profile)
                        }
                        is RoleGateResult.DeniedWrongApp -> {
                            authRepository.signOut()
                            _uiState.value = SessionUiState.Blocked(SessionBlockReason.WRONG_APP)
                        }
                    }
                }
                is SynneraResult.Error -> {
                    val reason = when (result.toProfileError()) {
                        ProfileError.NotProvisioned -> SessionBlockReason.NOT_PROVISIONED
                        ProfileError.UnrecognizedRole -> SessionBlockReason.UNRECOGNIZED_ROLE
                        ProfileError.PermissionDenied -> SessionBlockReason.PERMISSION_DENIED
                        ProfileError.Network -> SessionBlockReason.NETWORK
                        ProfileError.Unknown -> SessionBlockReason.UNKNOWN
                    }
                    if (!reason.allowsRetry) {
                        authRepository.signOut()
                    }
                    _uiState.value = SessionUiState.Blocked(reason)
                }
                is SynneraResult.Loading -> Unit
            }
        }
    }

    companion object {
        fun factory(
            appType: SynneraAppType,
            authRepository: AuthRepository,
            userProfileRepository: UserProfileRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(SessionViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return SessionViewModel(
                    appType = appType,
                    authRepository = authRepository,
                    userProfileRepository = userProfileRepository,
                ) as T
            }
        }
    }
}
