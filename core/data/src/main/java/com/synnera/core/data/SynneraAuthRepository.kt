package com.synnera.core.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.synnera.core.domain.AuthError
import com.synnera.core.domain.AuthRepository
import com.synnera.core.domain.AuthUser
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.toSynneraError
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Firebase Authentication implementation of AuthRepository.
 *
 * All Firebase Auth SDK calls live strictly inside :core:data.
 * Emails and passwords are never logged or stored outside Firebase Auth's own session management.
 */
class SynneraAuthRepository(
    private val firebaseAuth: FirebaseAuth,
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): SynneraResult<AuthUser> {
        val trimmedEmail = email.trim()
        return try {
            val result = firebaseAuth
                .signInWithEmailAndPassword(trimmedEmail, password)
                .awaitTask()
            val user = result.user
            if (user != null) {
                SynneraResult.Success(AuthUser(uid = user.uid, email = user.email))
            } else {
                AuthError.Unknown.toSynneraError()
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            FirebaseAuthErrorMapper.map(throwable).toSynneraError()
        }
    }

    override suspend fun sendPasswordReset(email: String): SynneraResult<Unit> {
        val trimmedEmail = email.trim()
        return try {
            firebaseAuth
                .sendPasswordResetEmail(trimmedEmail)
                .awaitTask()
            SynneraResult.Success(Unit)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            FirebaseAuthErrorMapper.map(throwable).toSynneraError()
        }
    }

    override fun currentUser(): AuthUser? {
        val user = firebaseAuth.currentUser ?: return null
        return AuthUser(uid = user.uid, email = user.email)
    }

    override fun signOut() {
        firebaseAuth.signOut()
    }

    companion object {
        fun create(context: Context): SynneraAuthRepository {
            val appContext = context.applicationContext
            val firebaseApp = FirebaseApp.getApps(appContext).firstOrNull()
                ?: FirebaseApp.initializeApp(appContext)
                ?: error("FirebaseApp could not be initialised. Verify google-services.json configuration.")
            return SynneraAuthRepository(FirebaseAuth.getInstance(firebaseApp))
        }
    }
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { completedTask ->
        val exception = completedTask.exception
        when {
            exception != null -> continuation.resumeWithException(exception)
            completedTask.isCanceled -> continuation.cancel()
            else -> continuation.resume(completedTask.result)
        }
    }
}
