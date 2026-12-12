package com.synnera.core.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.synnera.core.domain.SecurityProbe
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeEvaluator
import com.synnera.core.domain.SecurityProbeExecution
import com.synnera.core.domain.SecurityProbeRepository
import com.synnera.core.domain.SecurityProbeTarget
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

internal fun interface SecurityProbeExecutor {
    suspend fun execute(
        uid: String,
        target: SecurityProbeTarget,
        source: Source,
        limit: Long,
    )
}

/**
 * Read-only Cloud Firestore implementation of [SecurityProbeRepository].
 *
 * Guarantees:
 * - Strictly read-only (get() only — never writes, updates, or deletes).
 * - Every collection probe enforces limit(1).
 * - Always reads from Source.SERVER so offline cache can never mask a rules problem.
 * - Immediately discards snapshots — never inspects, logs, stores, or returns document contents.
 */
class FirestoreSecurityProbeRepository internal constructor(
    private val executor: SecurityProbeExecutor,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : SecurityProbeRepository {

    constructor(
        firestore: FirebaseFirestore,
        timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    ) : this(
        executor = SecurityProbeExecutor { uid, target, source, limit ->
            when (target) {
                SecurityProbeTarget.OwnUserDocument -> {
                    firestore
                        .collection(USERS_COLLECTION)
                        .document(uid)
                        .get(source)
                        .awaitTask()
                }
                is SecurityProbeTarget.CollectionRead -> {
                    firestore
                        .collection(target.collection)
                        .limit(limit)
                        .get(source)
                        .awaitTask()
                }
                is SecurityProbeTarget.CollectionWhereEqual -> {
                    firestore
                        .collection(target.collection)
                        .whereEqualTo(target.field, target.value)
                        .limit(limit)
                        .get(source)
                        .awaitTask()
                }
                is SecurityProbeTarget.DocumentRead -> {
                    firestore
                        .collection(target.collection)
                        .document(target.documentId)
                        .get(source)
                        .awaitTask()
                }
            }
            // Snapshot intentionally discarded: never read, store, or log document contents.
        },
        timeoutMs = timeoutMs,
    )

    override suspend fun runProbes(
        uid: String,
        probes: List<SecurityProbe>,
    ): List<SecurityProbeExecution> {
        val normalizedUid = uid.trim()
        return probes.map { probe ->
            val actual = runSingleProbe(normalizedUid, probe)
            val result = SecurityProbeEvaluator.evaluate(
                expected = probe.expected,
                actual = actual,
            )
            SecurityProbeExecution(
                probe = probe,
                actual = actual,
                result = result,
            )
        }
    }

    private suspend fun runSingleProbe(
        uid: String,
        probe: SecurityProbe,
    ): SecurityProbeActual {
        if (probe.target is SecurityProbeTarget.OwnUserDocument && uid.isEmpty()) {
            return SecurityProbeActual.OTHER_ERROR
        }

        return try {
            withTimeout(timeoutMs) {
                executor.execute(
                    uid = uid,
                    target = probe.target,
                    source = REQUIRED_SOURCE,
                    limit = MAX_DOCS_PER_PROBE,
                )
            }
            SecurityProbeActual.ALLOWED
        } catch (timeout: TimeoutCancellationException) {
            SecurityProbeActual.NETWORK_ERROR
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            classifyError(throwable)
        }
    }

    private fun classifyError(throwable: Throwable?): SecurityProbeActual {
        if (throwable == null) return SecurityProbeActual.OTHER_ERROR

        return when (throwable) {
            is TimeoutCancellationException,
            is FirebaseNetworkException,
            is IOException,
            -> SecurityProbeActual.NETWORK_ERROR

            is FirebaseFirestoreException -> when (throwable.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> SecurityProbeActual.DENIED
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED,
                -> SecurityProbeActual.NETWORK_ERROR
                else -> SecurityProbeActual.OTHER_ERROR
            }

            else -> {
                val cause = throwable.cause
                if (cause != null && cause !== throwable) {
                    classifyError(cause)
                } else {
                    SecurityProbeActual.OTHER_ERROR
                }
            }
        }
    }

    companion object {
        private const val USERS_COLLECTION = "users"
        internal const val MAX_DOCS_PER_PROBE: Long = 1L
        internal const val DEFAULT_TIMEOUT_MS: Long = 15_000L
        internal val REQUIRED_SOURCE: Source = Source.SERVER

        fun create(context: Context): FirestoreSecurityProbeRepository {
            val appContext = context.applicationContext
            val firebaseApp = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)
                ?: error("FirebaseApp could not be initialised. Verify google-services.json configuration.")
            return FirestoreSecurityProbeRepository(
                firestore = FirebaseFirestore.getInstance(firebaseApp),
            )
        }
    }
}
