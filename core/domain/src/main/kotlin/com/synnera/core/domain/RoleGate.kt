package com.synnera.core.domain

/**
 * Outcome of checking whether a loaded UserProfile is allowed in a specific Synnera app.
 */
sealed interface RoleGateResult {
    data object Allowed : RoleGateResult
    data class DeniedWrongApp(
        val expectedApp: SynneraAppType,
        val actualRole: UserRole,
    ) : RoleGateResult
    data class DeniedInactive(
        val role: UserRole,
    ) : RoleGateResult
}

/**
 * Pure role and account-status gate deciding whether a loaded profile may enter a Synnera app.
 *
 * Rules (matching the existing PWA):
 * 1. The user's role must match the app being opened.
 * 2. If role is PARTY, EMPLOYEE, or SALESPERSON and status == AccountStatus.INACTIVE, access is denied.
 * 3. ADMIN accounts are never denied based on status.
 * 4. Missing status (null) or ACTIVE is treated as active.
 */
object RoleGate {

    fun requiredRoleFor(appType: SynneraAppType): UserRole = when (appType) {
        SynneraAppType.PARTY -> UserRole.PARTY
        SynneraAppType.ADMIN -> UserRole.ADMIN
        SynneraAppType.SALES -> UserRole.SALESPERSON
        SynneraAppType.EMPLOYEE -> UserRole.EMPLOYEE
    }

    fun evaluate(appType: SynneraAppType, profile: UserProfile): RoleGateResult {
        val requiredRole = requiredRoleFor(appType)
        if (profile.role != requiredRole) {
            return RoleGateResult.DeniedWrongApp(
                expectedApp = appType,
                actualRole = profile.role,
            )
        }

        if (profile.role != UserRole.ADMIN && profile.status == AccountStatus.INACTIVE) {
            return RoleGateResult.DeniedInactive(role = profile.role)
        }

        return RoleGateResult.Allowed
    }
}
