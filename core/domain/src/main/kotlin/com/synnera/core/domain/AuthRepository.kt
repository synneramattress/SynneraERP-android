package com.synnera.core.domain

/**
 * Contract for Synnera email/password authentication.
 *
 * Implemented in :core:data using Firebase Auth; consumed by :core:auth and apps.
 */
interface AuthRepository {
    suspend fun signIn(email: String, password: String): SynneraResult<AuthUser>
    suspend fun sendPasswordReset(email: String): SynneraResult<Unit>
    fun currentUser(): AuthUser?
    fun signOut()
}
