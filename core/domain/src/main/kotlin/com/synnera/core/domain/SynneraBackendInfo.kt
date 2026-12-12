package com.synnera.core.domain

/**
 * Plain pure-Kotlin representation of the connected backend project.
 * Keeps Firebase SDK types isolated strictly inside :core:data.
 */
data class SynneraBackendInfo(
    val projectId: String?,
)
