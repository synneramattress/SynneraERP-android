package com.synnera.core.domain

/**
 * Role-keyed catalog of read-only Firestore security rule probes.
 *
 * Expectations reflect the deployed Synnera Firestore security rules (V2.16.49).
 * Admin, Salesperson, and Employee probe lists can be added here in later parts.
 */
object SecurityProbeCatalog {

    private val partyProbes: List<SecurityProbe> = listOf(
        SecurityProbe(
            id = "own_user_profile",
            name = "Own user profile",
            pathLabel = "users/{own uid}",
            target = SecurityProbeTarget.OwnUserDocument,
            expected = SecurityProbeExpectation.ALLOWED,
        ),
        SecurityProbe(
            id = "rate_master",
            name = "rateMaster",
            pathLabel = "rateMaster (limit 1)",
            target = SecurityProbeTarget.CollectionRead(collection = "rateMaster"),
            expected = SecurityProbeExpectation.ALLOWED,
        ),
        SecurityProbe(
            id = "suppliers",
            name = "suppliers",
            pathLabel = "suppliers (limit 1)",
            target = SecurityProbeTarget.CollectionRead(collection = "suppliers"),
            expected = SecurityProbeExpectation.DENIED,
        ),
        SecurityProbe(
            id = "payments",
            name = "payments",
            pathLabel = "payments (limit 1)",
            target = SecurityProbeTarget.CollectionRead(collection = "payments"),
            expected = SecurityProbeExpectation.DENIED,
        ),
        SecurityProbe(
            id = "admin_costing_settings",
            name = "admin_costing_settings",
            pathLabel = "admin_costing_settings (limit 1)",
            target = SecurityProbeTarget.CollectionRead(collection = "admin_costing_settings"),
            expected = SecurityProbeExpectation.DENIED,
        ),
        SecurityProbe(
            id = "users_list_by_role",
            name = "users (list by role)",
            pathLabel = "users where role == \"party\" (limit 1)",
            target = SecurityProbeTarget.CollectionWhereEqual(
                collection = "users",
                field = "role",
                value = "party",
            ),
            expected = SecurityProbeExpectation.DENIED,
        ),
        SecurityProbe(
            id = "settings_company",
            name = "settings/company",
            pathLabel = "settings/company",
            target = SecurityProbeTarget.DocumentRead(
                collection = "settings",
                documentId = "company",
            ),
            expected = SecurityProbeExpectation.DENIED,
        ),
    )

    private val probesByRole: Map<UserRole, List<SecurityProbe>> = mapOf(
        UserRole.PARTY to partyProbes,
        UserRole.ADMIN to emptyList(),
        UserRole.SALESPERSON to emptyList(),
        UserRole.EMPLOYEE to emptyList(),
    )

    fun probesFor(role: UserRole): List<SecurityProbe> =
        probesByRole[role].orEmpty()
}
