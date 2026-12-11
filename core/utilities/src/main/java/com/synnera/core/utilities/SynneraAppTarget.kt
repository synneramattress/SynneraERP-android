package com.synnera.core.utilities

/**
 * Canonical registry of the four independent native Android applications
 * for Synnera Mattress LLP.
 *
 * Application IDs are locked here as the single source of truth so all
 * shared foundation and diagnostic layers remain consistent with Gradle.
 */
enum class SynneraAppTarget(
    val displayName: String,
    val shortLabel: String,
    val applicationId: String,
    val moduleName: String,
    val audienceSummary: String,
) {
    PARTY(
        displayName = "Synnera Party",
        shortLabel = "Party",
        applicationId = "com.synnera.party",
        moduleName = ":app-party",
        audienceSummary = "Channel partners, dealers, and distributors",
    ),
    ADMIN(
        displayName = "Synnera Admin",
        shortLabel = "Admin",
        applicationId = "com.synnera.admin",
        moduleName = ":app-admin",
        audienceSummary = "Management, ERP administration, and governance",
    ),
    SALES(
        displayName = "Synnera Sales",
        shortLabel = "Sales",
        applicationId = "com.synnera.sales",
        moduleName = ":app-sales",
        audienceSummary = "Field sales representatives and territory teams",
    ),
    EMPLOYEE(
        displayName = "Synnera Employee",
        shortLabel = "Employee",
        applicationId = "com.synnera.employee",
        moduleName = ":app-employee",
        audienceSummary = "Internal operations, factory, and staff teams",
    );

    companion object {
        fun fromApplicationId(applicationId: String): SynneraAppTarget? =
            entries.firstOrNull { it.applicationId == applicationId }
    }
}
