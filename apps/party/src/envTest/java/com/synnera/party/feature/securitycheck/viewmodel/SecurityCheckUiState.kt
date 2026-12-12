package com.synnera.party.feature.securitycheck.viewmodel

import com.synnera.core.domain.SecurityProbeExecution
import com.synnera.core.domain.SecurityProbeResult

/**
 * UI state for the Test-only Firestore security check screen.
 */
data class SecurityCheckUiState(
    val isRunning: Boolean = false,
    val executions: List<SecurityProbeExecution> = emptyList(),
) {
    val totalCount: Int
        get() = executions.size

    val passedCount: Int
        get() = executions.count { it.result == SecurityProbeResult.PASS }

    val attentionCount: Int
        get() = executions.count { it.result != SecurityProbeResult.PASS }

    val allPassed: Boolean
        get() = executions.isNotEmpty() && attentionCount == 0
}
