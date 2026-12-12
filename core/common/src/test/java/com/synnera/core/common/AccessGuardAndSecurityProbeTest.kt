package com.synnera.core.common

import com.synnera.core.domain.AccessDecision
import com.synnera.core.domain.AccessGuard
import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeCatalog
import com.synnera.core.domain.SecurityProbeEvaluator
import com.synnera.core.domain.SecurityProbeExpectation
import com.synnera.core.domain.SecurityProbeResult
import com.synnera.core.domain.SecurityProbeTarget
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.VerifiedSessionAccess
import java.lang.reflect.Modifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessGuardAndSecurityProbeTest {

    @Test
    fun accessGuardMatchesRoleGateAcrossAllAppRoleAndStatusCombinations() {
        val expectedMatches = mapOf(
            SynneraAppType.PARTY to UserRole.PARTY,
            SynneraAppType.ADMIN to UserRole.ADMIN,
            SynneraAppType.SALES to UserRole.SALESPERSON,
            SynneraAppType.EMPLOYEE to UserRole.EMPLOYEE,
        )
        val allStatuses = listOf(AccountStatus.ACTIVE, AccountStatus.INACTIVE, null)

        for (appType in SynneraAppType.entries) {
            for (role in UserRole.entries) {
                for (status in allStatuses) {
                    val profile = UserProfile(
                        uid = "uid-guard",
                        email = "user@synnera.example",
                        name = "Guard User",
                        role = role,
                        status = status,
                        phone = null,
                        company = null,
                    )
                    val decision = AccessGuard.evaluate(appType, profile)
                    val roleMatches = expectedMatches[appType] == role

                    when {
                        !roleMatches -> {
                            assertTrue(decision is AccessDecision.DeniedWrongApp)
                            assertFalse(AccessGuard.isAllowed(appType, profile))
                        }
                        role != UserRole.ADMIN && status == AccountStatus.INACTIVE -> {
                            assertEquals(AccessDecision.DeniedInactive(role), decision)
                            assertFalse(AccessGuard.isAllowed(appType, profile))
                        }
                        else -> {
                            assertTrue(decision is AccessDecision.Allowed)
                            val allowed = decision as AccessDecision.Allowed
                            assertEquals(appType, allowed.access.appType)
                            assertEquals(profile, allowed.access.profile)
                            assertEquals(role, allowed.access.role)
                            assertTrue(AccessGuard.isAllowed(appType, profile))
                        }
                    }
                }
            }
        }
    }

    @Test
    fun verifiedSessionAccessCannotBeConstructedDirectlyByFeatureModules() {
        val publicConstructors = VerifiedSessionAccess::class.java.constructors
            .filter { Modifier.isPublic(it.modifiers) }
        assertTrue(
            "VerifiedSessionAccess must not expose a public constructor so feature code cannot bypass AccessGuard",
            publicConstructors.isEmpty(),
        )
    }

    @Test
    fun partyProbeCatalogMatchesDeployedFirestoreSecurityRuleExpectations() {
        val probes = SecurityProbeCatalog.probesFor(UserRole.PARTY)
        assertEquals(7, probes.size)

        val byId = probes.associateBy { it.id }

        assertEquals(SecurityProbeExpectation.ALLOWED, byId.getValue("own_user_profile").expected)
        assertEquals(SecurityProbeTarget.OwnUserDocument, byId.getValue("own_user_profile").target)

        assertEquals(SecurityProbeExpectation.ALLOWED, byId.getValue("rate_master").expected)
        assertEquals(SecurityProbeTarget.CollectionRead("rateMaster"), byId.getValue("rate_master").target)

        assertEquals(SecurityProbeExpectation.DENIED, byId.getValue("suppliers").expected)
        assertEquals(SecurityProbeTarget.CollectionRead("suppliers"), byId.getValue("suppliers").target)

        assertEquals(SecurityProbeExpectation.DENIED, byId.getValue("payments").expected)
        assertEquals(SecurityProbeTarget.CollectionRead("payments"), byId.getValue("payments").target)

        assertEquals(SecurityProbeExpectation.DENIED, byId.getValue("admin_costing_settings").expected)
        assertEquals(
            SecurityProbeTarget.CollectionRead("admin_costing_settings"),
            byId.getValue("admin_costing_settings").target,
        )

        assertEquals(SecurityProbeExpectation.DENIED, byId.getValue("users_list_by_role").expected)
        assertEquals(
            SecurityProbeTarget.CollectionWhereEqual("users", "role", "party"),
            byId.getValue("users_list_by_role").target,
        )

        assertEquals(SecurityProbeExpectation.DENIED, byId.getValue("settings_company").expected)
        assertEquals(
            SecurityProbeTarget.DocumentRead("settings", "company"),
            byId.getValue("settings_company").target,
        )
    }

    @Test
    fun evaluatorReportsAllExpectedPassFailAndErrorMappings() {
        assertEquals(
            SecurityProbeResult.PASS,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.ALLOWED, SecurityProbeActual.ALLOWED),
        )
        assertEquals(
            SecurityProbeResult.FAIL_UNEXPECTED_DENIED,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.ALLOWED, SecurityProbeActual.DENIED),
        )
        assertEquals(
            SecurityProbeResult.PASS,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.DENIED, SecurityProbeActual.DENIED),
        )
        assertEquals(
            SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.DENIED, SecurityProbeActual.ALLOWED),
        )
        assertEquals(
            SecurityProbeResult.ERROR_NETWORK,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.ALLOWED, SecurityProbeActual.NETWORK_ERROR),
        )
        assertEquals(
            SecurityProbeResult.ERROR_NETWORK,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.DENIED, SecurityProbeActual.NETWORK_ERROR),
        )
        assertEquals(
            SecurityProbeResult.ERROR_OTHER,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.ALLOWED, SecurityProbeActual.OTHER_ERROR),
        )
        assertEquals(
            SecurityProbeResult.ERROR_OTHER,
            SecurityProbeEvaluator.evaluate(SecurityProbeExpectation.DENIED, SecurityProbeActual.OTHER_ERROR),
        )
    }
}
