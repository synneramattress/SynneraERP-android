package com.synnera.core.foundation.state

import androidx.lifecycle.ViewModel
import com.synnera.core.foundation.backend.PhaseOneBackendReadinessProvider
import com.synnera.core.foundation.backend.SubsystemBoundaryStatus
import com.synnera.core.foundation.backend.SynneraBackendReadinessProvider
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.utilities.SynneraError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Standard sealed UI state contract for future ViewModels across all four Synnera apps.
 */
sealed interface SynneraUiState<out T> {
    data object Loading : SynneraUiState<Nothing>
    data class Success<T>(val data: T) : SynneraUiState<T>
    data class Error(val error: SynneraError) : SynneraUiState<Nothing>
}

data class SharedModuleDescriptor(
    val modulePath: String,
    val responsibility: String,
)

data class FoundationSnapshot(
    val appConfig: SynneraAppConfig,
    val linkedModules: List<SharedModuleDescriptor>,
    val backendBoundaries: List<SubsystemBoundaryStatus>,
)

class SynneraFoundationViewModel(
    initialConfig: SynneraAppConfig,
    backendReadinessProvider: SynneraBackendReadinessProvider = PhaseOneBackendReadinessProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FoundationSnapshot(
            appConfig = initialConfig,
            linkedModules = defaultSharedModules(),
            backendBoundaries = backendReadinessProvider.inspectReadiness(),
        ),
    )
    val uiState: StateFlow<FoundationSnapshot> = _uiState.asStateFlow()

    companion object {
        fun defaultSharedModules(): List<SharedModuleDescriptor> = listOf(
            SharedModuleDescriptor(
                modulePath = ":core:foundation",
                responsibility = "App shell, lifecycle base, state contracts, and backend boundaries",
            ),
            SharedModuleDescriptor(
                modulePath = ":core:designsystem",
                responsibility = "Synnera M3 theme (#330066 / #FFD700), typography, icons, and shared UI",
            ),
            SharedModuleDescriptor(
                modulePath = ":core:utilities",
                responsibility = "App target registry, Result/Error primitives, dispatchers, and formatters",
            ),
        )
    }
}
