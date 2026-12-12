package com.synnera.core.domain

/**
 * Pure domain contract for executing read-only Firestore security probes.
 *
 * Implementations must:
 * - Perform read-only queries only (never write, update, or delete)
 * - Limit every collection query to 1 document
 * - Read from the server (never mask rule results with offline cache)
 * - Never log, store, or return any document content
 */
interface SecurityProbeRepository {
    suspend fun runProbes(
        uid: String,
        probes: List<SecurityProbe>,
    ): List<SecurityProbeExecution>
}
