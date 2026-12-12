package com.synnera.core.domain

/**
 * Verified session access token proving that [profile] passed [RoleGate] (including role match
 * and active-account checks) for [appType].
 *
 * Implemented strictly by a private class inside this file so feature code and app modules
 * cannot fabricate or implement a verified session without going through [AccessGuard.evaluate].
 */
sealed interface VerifiedSessionAccess {
    val appType: SynneraAppType
    val profile: UserProfile
    val role: UserRole
        get() = profile.role
    val uid: String
        get() = profile.uid
}

private data class GrantedSessionAccess(
    override val appType: SynneraAppType,
    override val profile: UserProfile,
) : VerifiedSessionAccess {
    override fun toString(): String =
        "VerifiedSessionAccess(appType=$appType, role=$role, status=${profile.status})"
}

/**
 * Outcome of evaluating whether a loaded [UserProfile] may access a Synnera app.
 */
sealed interface AccessDecision {
    data class Allowed(
        val access: VerifiedSessionAccess,
    ) : AccessDecision

    data class DeniedWrongApp(
        val expectedApp: SynneraAppType,
        val actualRole: UserRole,
    ) : AccessDecision

    data class DeniedInactive(
        val role: UserRole,
    ) : AccessDecision
}

/**
 * Reusable pure-Kotlin access guard shared across all four Synnera apps.
 *
 * Wraps [RoleGate] (including the Part 2.4 INACTIVE check) and is the single entry point
 * that produces [VerifiedSessionAccess] for the session's Ready state.
 *
 * Reminder: Firestore security rules are the real protection of Synnera data; UI hiding
 * based on [VerifiedSessionAccess.role] is only convenience.
 */
object AccessGuard {

    fun evaluate(appType: SynneraAppType, profile: UserProfile): AccessDecision =
        when (val gate = RoleGate.evaluate(appType, profile)) {
            RoleGateResult.Allowed -> AccessDecision.Allowed(
                access = GrantedSessionAccess(
                    appType = appType,
                    profile = profile,
                ),
            )
            is RoleGateResult.DeniedWrongApp -> AccessDecision.DeniedWrongApp(
                expectedApp = gate.expectedApp,
                actualRole = gate.actualRole,
            )
            is RoleGateResult.DeniedInactive -> AccessDecision.DeniedInactive(
                role = gate.role,
            )
        }

    fun isAllowed(appType: SynneraAppType, profile: UserProfile): Boolean =
        evaluate(appType, profile) is AccessDecision.Allowed
}
