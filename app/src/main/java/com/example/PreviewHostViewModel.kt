package com.example

import androidx.lifecycle.ViewModel
import com.synnera.core.foundation.backend.PhaseOneBackendReadinessProvider
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.foundation.state.FoundationSnapshot
import com.synnera.core.foundation.state.SynneraFoundationViewModel
import com.synnera.core.utilities.SynneraAppTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PreviewHostUiState(
    val selectedTarget: SynneraAppTarget,
    val snapshot: FoundationSnapshot,
)

class PreviewHostViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(buildState(SynneraAppTarget.PARTY))
    val uiState: StateFlow<PreviewHostUiState> = _uiState.asStateFlow()

    fun selectTarget(target: SynneraAppTarget) {
        _uiState.update { buildState(target) }
    }

    private fun buildState(target: SynneraAppTarget): PreviewHostUiState {
        val config = SynneraAppConfig(
            target = target,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            isDebugBuild = BuildConfig.DEBUG,
        )
        return PreviewHostUiState(
            selectedTarget = target,
            snapshot = FoundationSnapshot(
                appConfig = config,
                linkedModules = SynneraFoundationViewModel.defaultSharedModules(),
                backendBoundaries = PhaseOneBackendReadinessProvider.inspectReadiness(),
            ),
        )
    }
}
