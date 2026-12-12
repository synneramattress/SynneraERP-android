package com.synnera.core.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserProfileRepository
import com.synnera.core.domain.toSynneraError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

internal data class FirestoreDocumentRead(
    val exists: Boolean,
    val data: Map<String, Any?>?,
)

internal fun interface UserProfileDocumentFetcher {
    suspend fun fetch(uid: String, source: Source): FirestoreDocumentRead
}

/**
 * Read-only Cloud Firestore implementation of UserProfileRepository.
 *
 * Always reads users/{uid} from Source.SERVER (never falls back to cached local copies)
 * with a bounded 15-second timeout so deactivated or changed accounts cannot bypass checks
 * while offline. Never logs profile contents, email, or phone.
 */
class FirestoreUserProfileRepository internal constructor(
    private val documentFetcher: UserProfileDocumentFetcher,
    private val fallbackEmailProvider: (String) -> String? = { null },
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : UserProfileRepository {

    constructor(
        firestore: FirebaseFirestore,
        firebaseAuth: FirebaseAuth? = null,
        timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    ) : this(
        documentFetcher = UserProfileDocumentFetcher { uid, source ->
            val snapshot = firestore
                .collection(USERS_COLLECTION)
                .document(uid)
                .get(source)
                .awaitTask()
            FirestoreDocumentRead(
                exists = snapshot.exists(),
                data = snapshot.data,
            )
        },
        fallbackEmailProvider = { uid ->
            firebaseAuth
                ?.currentUser
                ?.takeIf { it.uid == uid }
                ?.email
        },
        timeoutMs = timeoutMs,
    )

    override suspend fun loadProfile(uid: String): SynneraResult<UserProfile> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty()) {
            return ProfileError.NotProvisioned.toSynneraError()
        }

        return try {
            val documentRead = withTimeout(timeoutMs) {
                documentFetcher.fetch(normalizedUid, REQUIRED_SOURCE)
            }
            UserProfileDocumentMapper.map(
                uid = normalizedUid,
                exists = documentRead.exists,
                data = documentRead.data,
                fallbackEmail = fallbackEmailProvider(normalizedUid),
            )
        } catch (timeout: TimeoutCancellationException) {
            FirestoreProfileErrorMapper.map(timeout).toSynneraError()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            FirestoreProfileErrorMapper.map(throwable).toSynneraError()
        }
    }

    companion object {
        private const val USERS_COLLECTION = "users"
        internal const val DEFAULT_TIMEOUT_MS = 15_000L
        internal val REQUIRED_SOURCE: Source = Source.SERVER

        fun create(context: Context): FirestoreUserProfileRepository {
            val appContext = context.applicationContext
            val firebaseApp = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)
                ?: error("FirebaseApp could not be initialised. Verify google-services.json configuration.")
            return FirestoreUserProfileRepository(
                firestore = FirebaseFirestore.getInstance(firebaseApp),
                firebaseAuth = FirebaseAuth.getInstance(firebaseApp),
            )
        }
    }
}
