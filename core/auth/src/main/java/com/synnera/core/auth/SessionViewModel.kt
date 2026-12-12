package com.synnera.core.auth

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synnera.core.domain.AccessDecision
import com.synnera.core.domain.AccessGuard
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraClock
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfileRepository
import com.synnera.core.domain.toProfileError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Resolves the signed-in user's profile and checks role + active status for a Synnera app.
 *
 * Depends strictly on domain interfaces (AuthRepository, UserProfileRepository), SynneraClock,
 * and RoleGate.
 *
 * Fail-safe:
 * - Never grants access when a profile is missing, unreadable, inactive (non-Admin), or wrong role.
 * - Silently re-checks against the server when returning to foreground after >= 10 minutes away.
 * - Only one silent re-check runs at a time; late results after sign-out are ignored.
 */
class SessionViewModel(
    private val appType: SynneraAppType,
    private val authRepository: AuthRepository,
    private val userProfileRepository: UserProfileRepository,
    private val clock: SynneraClock = SynneraClock { SystemClock.elapsedRealtime() },
    private val recheckIntervalMs: Long = DEFAULT_RECHECK_INTERVAL_MS,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.SignedOut)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var activeRequestId: Long = 0L
    private var loadJob: Job? = null
    private var silentRecheckJob: Job? = null
    private var backgroundedAtMs: Long? = null

    init {
        val existingUser = authRepository.currentUser()
        if (existingUser != null) {
            resolveProfileFor(existingUser)
        } else {
            _uiState.value = SessionUiState.SignedOut
        }
    }

    fun onSignedIn(user: AuthUser) {
        backgroundedAtMs = null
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
        cancelPendingWork()
        _uiState.value = SessionUiState.SignedOut
    }

    fun signOut() {
        cancelPendingWork()
        authRepository.signOut()
        _uiState.value = SessionUiState.SignedOut
    }

    /**
     * Call when the app genuinely moves to the background (not during configuration rotation).
     */
    fun onAppBackgrounded() {
        if (_uiState.value is SessionUiState.Ready) {
            backgroundedAtMs = clock.elapsedMillis()
        }
    }

    /**
     * Call when the app returns to the foreground. Silently re-verifies the user's server profile
     * if they were away for at least [recheckIntervalMs] (10 minutes by default).
     */
    fun onAppForegrounded() {
        val leftAt = backgroundedAtMs
        backgroundedAtMs = null

        if (leftAt == null) return
        if (_uiState.value !is SessionUiState.Ready) return

        val elapsedAwayMs = clock.elapsedMillis() - leftAt
        if (elapsedAwayMs < recheckIntervalMs) return
        if (silentRecheckJob?.isActive == true) return

        val user = authRepository.currentUser()
        if (user == null) {
            cancelPendingWork()
            _uiState.value = SessionUiState.SignedOut
            return
        }

        val requestId = activeRequestId
        silentRecheckJob = viewModelScope.launch {
            val result = userProfileRepository.loadProfile(user.uid)

            // Ignore late results if user signed out or another flow superseded this check
            if (requestId != activeRequestId || authRepository.currentUser()?.uid != user.uid) {
                return@launch
            }

            when (result) {
                is SynneraResult.Success -> {
                    val profile = result.data
                    when (val decision = AccessGuard.evaluate(appType, profile)) {
                        is AccessDecision.Allowed -> {
                            _uiState.value = SessionUiState.Ready(decision.access)
                        }
                        is AccessDecision.DeniedWrongApp -> {
                            authRepository.signOut()
                            _uiState.value = SessionUiState.Blocked(SessionBlockReason.WRONG_APP)
                        }
                        is AccessDecision.DeniedInactive -> {
                            authRepository.signOut()
                            _uiState.value = SessionUiState.Blocked(
                                reason = SessionBlockReason.ACCOUNT_INACTIVE,
                                blockedRole = decision.role,
                            )
                        }
                    }
                }
                is SynneraResult.Error -> {
                    val reason = mapProfileError(result.toProfileError())
                    // On silent foreground re-check, network/unknown errors keep the user on screen
                    if (!reason.allowsRetry) {
                        authRepository.signOut()
                        _uiState.value = SessionUiState.Blocked(reason)
                    }
                }
                is SynneraResult.Loading -> Unit
            }
        }
    }

    private fun resolveProfileFor(user: AuthUser) {
        cancelPendingWork()
        val requestId = activeRequestId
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
                    when (val decision = AccessGuard.evaluate(appType, profile)) {
                        is AccessDecision.Allowed -> {
                            _uiState.value = SessionUiState.Ready(decision.access)
                        }
                        is AccessDecision.DeniedWrongApp -> {
                            authRepository.signOut()
                            _uiState.value = SessionUiState.Blocked(SessionBlockReason.WRONG_APP)
                        }
                        is AccessDecision.DeniedInactive -> {
                            authRepository.signOut()
                            _uiState.value = SessionUiState.Blocked(
                                reason = SessionBlockReason.ACCOUNT_INACTIVE,
                                blockedRole = decision.role,
                            )
                        }
                    }
                }
                is SynneraResult.Error -> {
                    val reason = mapProfileError(result.toProfileError())
                    if (!reason.allowsRetry) {
                        authRepository.signOut()
                    }
                    _uiState.value = SessionUiState.Blocked(reason)
                }
                is SynneraResult.Loading -> Unit
            }
        }
    }

    private fun mapProfileError(error: ProfileError): SessionBlockReason = when (error) {
        ProfileError.NotProvisioned -> SessionBlockReason.NOT_PROVISIONED
        ProfileError.UnrecognizedRole -> SessionBlockReason.UNRECOGNIZED_ROLE
        ProfileError.PermissionDenied -> SessionBlockReason.PERMISSION_DENIED
        ProfileError.Network -> SessionBlockReason.NETWORK
        ProfileError.Unknown -> SessionBlockReason.UNKNOWN
    }

    private fun cancelPendingWork() {
        activeRequestId++
        loadJob?.cancel()
        loadJob = null
        silentRecheckJob?.cancel()
        silentRecheckJob = null
        backgroundedAtMs = null
    }

    companion object {
        const val DEFAULT_RECHECK_INTERVAL_MS: Long = 10L * 60L * 1_000L

        fun factory(
            appType: SynneraAppType,
            authRepository: AuthRepository,
            userProfileRepository: UserProfileRepository,
            clock: SynneraClock = SynneraClock { SystemClock.elapsedRealtime() },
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
                    clock = clock,
                ) as T
            }
        }
    }
}
