package com.synnera.core.common

import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.RoleGate
import com.synnera.core.domain.RoleGateResult
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserRoleAndGateTest {

    @Test
    fun userRoleParsesCaseInsensitivelyWithTrimmingAndRejectsUnknown() {
        assertEquals(UserRole.ADMIN, UserRole.parse("admin"))
        assertEquals(UserRole.ADMIN, UserRole.parse("  ADMIN  "))
        assertEquals(UserRole.PARTY, UserRole.parse("Party"))
        assertEquals(UserRole.SALESPERSON, UserRole.parse("  SalesPerson "))
        assertEquals(UserRole.EMPLOYEE, UserRole.parse("EMPLOYEE"))

        assertNull(UserRole.parse(null))
        assertNull(UserRole.parse(""))
        assertNull(UserRole.parse("   "))
        assertNull(UserRole.parse("manager"))
        assertNull(UserRole.parse("sales"))
    }

    @Test
    fun accountStatusParsesCaseInsensitivelyWithTrimmingAndReturnsNullWhenUnknown() {
        assertEquals(AccountStatus.ACTIVE, AccountStatus.parse("ACTIVE"))
        assertEquals(AccountStatus.ACTIVE, AccountStatus.parse("  active  "))
        assertEquals(AccountStatus.INACTIVE, AccountStatus.parse("inactive"))
        assertEquals(AccountStatus.INACTIVE, AccountStatus.parse(" InActive "))

        assertNull(AccountStatus.parse(null))
        assertNull(AccountStatus.parse(""))
        assertNull(AccountStatus.parse("   "))
        assertNull(AccountStatus.parse("SUSPENDED"))
    }

    @Test
    fun roleGateEvaluatesEveryAppRoleAndStatusCombination() {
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
                        uid = "uid-1",
                        email = "user@synnera.example",
                        name = "Test User",
                        role = role,
                        status = status,
                        phone = null,
                        company = null,
                    )
                    val result = RoleGate.evaluate(appType, profile)
                    val roleMatches = expectedMatches[appType] == role

                    when {
                        !roleMatches -> {
                            assertTrue(
                                "Expected DeniedWrongApp for app=$appType role=$role status=$status",
                                result is RoleGateResult.DeniedWrongApp,
                            )
                            val denied = result as RoleGateResult.DeniedWrongApp
                            assertEquals(appType, denied.expectedApp)
                            assertEquals(role, denied.actualRole)
                        }
                        role != UserRole.ADMIN && status == AccountStatus.INACTIVE -> {
                            assertEquals(
                                "Expected DeniedInactive for app=$appType role=$role status=$status",
                                RoleGateResult.DeniedInactive(role),
                                result,
                            )
                        }
                        else -> {
                            assertEquals(
                                "Expected Allowed for app=$appType role=$role status=$status",
                                RoleGateResult.Allowed,
                                result,
                            )
                        }
                    }
                }
            }
        }
    }
}
