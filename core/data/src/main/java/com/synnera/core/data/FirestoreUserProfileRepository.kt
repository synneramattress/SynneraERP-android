package com.synnera.core.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserProfileRepository
import com.synnera.core.domain.toSynneraError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

/**
 * Read-only Cloud Firestore implementation of UserProfileRepository.
 *
 * Reads only the single document users/{uid} (no listeners, no queries, no writes)
 * with a bounded timeout so the session check never hangs indefinitely.
 * Never logs profile contents, email, or phone.
 */
class FirestoreUserProfileRepository(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth? = null,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
) : UserProfileRepository {

    override suspend fun loadProfile(uid: String): SynneraResult<UserProfile> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty()) {
            return ProfileError.NotProvisioned.toSynneraError()
        }

        return try {
            val snapshot = withTimeout(timeoutMs) {
                firestore
                    .collection(USERS_COLLECTION)
                    .document(normalizedUid)
                    .get()
                    .awaitTask()
            }
            val fallbackEmail = firebaseAuth
                ?.currentUser
                ?.takeIf { it.uid == normalizedUid }
                ?.email
            UserProfileDocumentMapper.map(
                uid = normalizedUid,
                exists = snapshot.exists(),
                data = snapshot.data,
                fallbackEmail = fallbackEmail,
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
        private const val DEFAULT_TIMEOUT_MS = 15_000L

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
