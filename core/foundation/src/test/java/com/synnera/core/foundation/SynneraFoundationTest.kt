package com.synnera.core.foundation

import com.synnera.core.foundation.backend.BackendSubsystem
import com.synnera.core.foundation.backend.PhaseOneBackendReadinessProvider
import com.synnera.core.foundation.config.SynneraAppConfig
import com.synnera.core.foundation.state.SynneraFoundationViewModel
import com.synnera.core.utilities.SynneraAppTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SynneraFoundationTest {

    @Test
    fun `Phase 1_1 reports all backend subsystems as unconfigured`() {
        val statuses = PhaseOneBackendReadinessProvider.inspectReadiness()
        assertEquals(3, statuses.size)
        assertTrue(statuses.all { !it.isConfigured })
        assertEquals(
            setOf(
                BackendSubsystem.FIREBASE_AUTH,
                BackendSubsystem.CLOUD_FIRESTORE,
                BackendSubsystem.IMAGEKIT_MEDIA,
            ),
            statuses.map { it.subsystem }.toSet(),
        )
    }

    @Test
    fun `SynneraFoundationViewModel exposes target config and all three shared modules`() {
        val config = SynneraAppConfig(
            target = SynneraAppTarget.PARTY,
            versionName = "1.0.0",
            versionCode = 1,
            isDebugBuild = true,
        )
        val viewModel = SynneraFoundationViewModel(initialConfig = config)
        val snapshot = viewModel.uiState.value

        assertEquals("com.synnera.party", snapshot.appConfig.applicationId)
        assertEquals("Synnera Party", snapshot.appConfig.displayName)
        assertEquals("1.0.0 (1)", snapshot.appConfig.formattedVersion)
        assertEquals(
            listOf(":core:foundation", ":core:designsystem", ":core:utilities"),
            snapshot.linkedModules.map { it.modulePath },
        )
        assertFalse(snapshot.backendBoundaries.any { it.isConfigured })
    }
}
