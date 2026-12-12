package com.synnera.core.domain

/**
 * Read-only contract for loading the signed-in user's profile from users/{uid}.
 */
interface UserProfileRepository {
    suspend fun loadProfile(uid: String): SynneraResult<UserProfile>
}
