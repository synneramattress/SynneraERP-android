package com.synnera.core.foundation.config

import com.synnera.core.utilities.SynneraAppTarget

/**
 * Immutable runtime identity provided by each independent Synnera application module.
 */
data class SynneraAppConfig(
    val target: SynneraAppTarget,
    val versionName: String,
    val versionCode: Int,
    val isDebugBuild: Boolean,
    val phaseLabel: String = "Phase 1.1",
) {
    val applicationId: String get() = target.applicationId
    val displayName: String get() = target.displayName
    val formattedVersion: String get() = "$versionName ($versionCode)"
}
