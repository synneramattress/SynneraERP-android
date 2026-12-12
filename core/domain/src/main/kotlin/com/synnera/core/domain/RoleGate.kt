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
}

/**
 * Pure role gate deciding whether a loaded profile matches the app being opened.
 *
 * Generic across all four Synnera apps. AccountStatus.INACTIVE checks are added in Part 2.4.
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
        return if (profile.role == requiredRole) {
            RoleGateResult.Allowed
        } else {
            RoleGateResult.DeniedWrongApp(
                expectedApp = appType,
                actualRole = profile.role,
            )
        }
    }
}
