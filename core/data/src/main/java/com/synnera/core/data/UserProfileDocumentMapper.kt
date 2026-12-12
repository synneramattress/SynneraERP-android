package com.synnera.core.data

import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.toSynneraError

/**
 * Maps a raw users/{uid} field map into a validated UserProfile without importing Firebase SDK classes.
 */
object UserProfileDocumentMapper {

    fun map(
        uid: String,
        exists: Boolean,
        data: Map<String, Any?>?,
        fallbackEmail: String? = null,
    ): SynneraResult<UserProfile> {
        val normalizedUid = uid.trim()
        if (normalizedUid.isEmpty() || !exists || data == null) {
            return ProfileError.NotProvisioned.toSynneraError()
        }

        val role = UserRole.parse(data["role"] as? String)
            ?: return ProfileError.UnrecognizedRole.toSynneraError()

        val email = readOptionalText(data["email"]) ?: readOptionalText(fallbackEmail)
        val name = readOptionalText(data["name"])
        val status = AccountStatus.parse(data["status"] as? String)
        val phone = readOptionalText(data["phone"])
        val company = readOptionalText(data["company"])
        val compensationType = readOptionalText(data["compensationType"])
            ?: UserProfile.DEFAULT_COMPENSATION_TYPE

        return SynneraResult.Success(
            UserProfile(
                uid = normalizedUid,
                email = email,
                name = name,
                role = role,
                status = status,
                phone = phone,
                company = company,
                compensationType = compensationType,
            ),
        )
    }

    private fun readOptionalText(raw: Any?): String? =
        (raw as? String)?.trim()?.takeIf { it.isNotEmpty() }
}
