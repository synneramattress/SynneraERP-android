package com.synnera.core.domain

/**
 * Expected Firestore security rules decision for a read-only security probe.
 */
enum class SecurityProbeExpectation {
    ALLOWED,
    DENIED,
}

/**
 * Actual outcome observed when executing a read-only Firestore security probe.
 * Document contents are never stored or returned.
 */
enum class SecurityProbeActual {
    ALLOWED,
    DENIED,
    NETWORK_ERROR,
    OTHER_ERROR,
}

/**
 * Evaluated test-only security probe result.
 */
enum class SecurityProbeResult {
    PASS,
    FAIL_UNEXPECTED_ALLOWED,
    FAIL_UNEXPECTED_DENIED,
    ERROR_NETWORK,
    ERROR_OTHER,
}

/**
 * Read-only query target executed by a security probe.
 * All collection targets are strictly limited to 1 document in the data layer.
 */
sealed interface SecurityProbeTarget {
    data object OwnUserDocument : SecurityProbeTarget
    data class CollectionRead(val collection: String) : SecurityProbeTarget
    data class CollectionWhereEqual(
        val collection: String,
        val field: String,
        val value: String,
    ) : SecurityProbeTarget
    data class DocumentRead(
        val collection: String,
        val documentId: String,
    ) : SecurityProbeTarget
}

/**
 * Definition of one read-only Firestore security rule probe.
 */
data class SecurityProbe(
    val id: String,
    val name: String,
    val pathLabel: String,
    val target: SecurityProbeTarget,
    val expected: SecurityProbeExpectation,
)

/**
 * Result of running a single [SecurityProbe] without retaining any document data.
 */
data class SecurityProbeExecution(
    val probe: SecurityProbe,
    val actual: SecurityProbeActual,
    val result: SecurityProbeResult,
)

/**
 * Pure evaluator mapping an expected vs actual probe outcome into [SecurityProbeResult].
 */
object SecurityProbeEvaluator {

    fun evaluate(
        expected: SecurityProbeExpectation,
        actual: SecurityProbeActual,
    ): SecurityProbeResult = when (actual) {
        SecurityProbeActual.ALLOWED -> when (expected) {
            SecurityProbeExpectation.ALLOWED -> SecurityProbeResult.PASS
            SecurityProbeExpectation.DENIED -> SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED
        }
        SecurityProbeActual.DENIED -> when (expected) {
            SecurityProbeExpectation.DENIED -> SecurityProbeResult.PASS
            SecurityProbeExpectation.ALLOWED -> SecurityProbeResult.FAIL_UNEXPECTED_DENIED
        }
        SecurityProbeActual.NETWORK_ERROR -> SecurityProbeResult.ERROR_NETWORK
        SecurityProbeActual.OTHER_ERROR -> SecurityProbeResult.ERROR_OTHER
    }
}
