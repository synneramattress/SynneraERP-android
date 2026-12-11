package com.synnera.core.foundation.backend

/**
 * Architectural boundary definitions for future integration with the existing
 * Synnera Mattress LLP backend (Firebase & ImageKit owned by synneramattress@gmail.com).
 *
 * Phase 1.1 intentionally provides ONLY boundary contracts and readiness inspection.
 * No Firebase SDKs, credentials, or network calls are initialized here.
 */
enum class BackendSubsystem {
    FIREBASE_AUTH,
    CLOUD_FIRESTORE,
    IMAGEKIT_MEDIA,
}

data class SubsystemBoundaryStatus(
    val subsystem: BackendSubsystem,
    val displayName: String,
    val isConfigured: Boolean,
    val plannedPhase: String,
    val architectureNote: String,
)

interface SynneraBackendReadinessProvider {
    fun inspectReadiness(): List<SubsystemBoundaryStatus>
}

object PhaseOneBackendReadinessProvider : SynneraBackendReadinessProvider {
    override fun inspectReadiness(): List<SubsystemBoundaryStatus> = listOf(
        SubsystemBoundaryStatus(
            subsystem = BackendSubsystem.FIREBASE_AUTH,
            displayName = "Firebase Authentication",
            isConfigured = false,
            plannedPhase = "Deferred",
            architectureNote = "Will connect to existing Synnera Firebase project in a later phase.",
        ),
        SubsystemBoundaryStatus(
            subsystem = BackendSubsystem.CLOUD_FIRESTORE,
            displayName = "Cloud Firestore (ERP Data)",
            isConfigured = false,
            plannedPhase = "Deferred",
            architectureNote = "Repository contracts isolated from UI; no parallel database created.",
        ),
        SubsystemBoundaryStatus(
            subsystem = BackendSubsystem.IMAGEKIT_MEDIA,
            displayName = "ImageKit Media Delivery",
            isConfigured = false,
            plannedPhase = "Deferred",
            architectureNote = "Client-safe URL pipeline planned; no private keys embedded in APK.",
        ),
    )
}
