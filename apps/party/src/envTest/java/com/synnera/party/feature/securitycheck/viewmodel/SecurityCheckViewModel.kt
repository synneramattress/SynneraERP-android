package com.synnera.party.feature.securitycheck.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.synnera.core.domain.SecurityProbeCatalog
import com.synnera.core.domain.SecurityProbeRepository
import com.synnera.core.domain.UserRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Runs read-only Firestore security probes for the verified signed-in user in the Test flavor.
 *
 * Never stores, logs, or exposes document contents.
 */
class SecurityCheckViewModel(
    private val uid: String,
    private val role: UserRole,
    private val repository: SecurityProbeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityCheckUiState(isRunning = true))
    val uiState: StateFlow<SecurityCheckUiState> = _uiState.asStateFlow()

    private var activeRunJob: Job? = null

    init {
        runChecks()
    }

    fun runAgain() {
        if (activeRunJob?.isActive == true) return
        runChecks()
    }

    private fun runChecks() {
        val probes = SecurityProbeCatalog.probesFor(role)
        _uiState.value = _uiState.value.copy(isRunning = true)

        activeRunJob = viewModelScope.launch {
            val results = repository.runProbes(uid = uid, probes = probes)
            _uiState.value = SecurityCheckUiState(
                isRunning = false,
                executions = results,
            )
        }
    }

    companion object {
        fun factory(
            uid: String,
            role: UserRole,
            repository: SecurityProbeRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(SecurityCheckViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return SecurityCheckViewModel(
                    uid = uid,
                    role = role,
                    repository = repository,
                ) as T
            }
        }
    }
}
