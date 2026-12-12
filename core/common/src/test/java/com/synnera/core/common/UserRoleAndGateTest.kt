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
    fun roleGateEvaluatesEveryAppAndRoleCombination() {
        val expectedMatches = mapOf(
            SynneraAppType.PARTY to UserRole.PARTY,
            SynneraAppType.ADMIN to UserRole.ADMIN,
            SynneraAppType.SALES to UserRole.SALESPERSON,
            SynneraAppType.EMPLOYEE to UserRole.EMPLOYEE,
        )

        for (appType in SynneraAppType.entries) {
            for (role in UserRole.entries) {
                val profile = UserProfile(
                    uid = "uid-1",
                    email = "user@synnera.example",
                    name = "Test User",
                    role = role,
                    status = AccountStatus.ACTIVE,
                    phone = null,
                    company = null,
                )
                val result = RoleGate.evaluate(appType, profile)
                if (expectedMatches[appType] == role) {
                    assertEquals(
                        "Expected Allowed for app=$appType with role=$role",
                        RoleGateResult.Allowed,
                        result,
                    )
                } else {
                    assertTrue(
                        "Expected DeniedWrongApp for app=$appType with role=$role",
                        result is RoleGateResult.DeniedWrongApp,
                    )
                    val denied = result as RoleGateResult.DeniedWrongApp
                    assertEquals(appType, denied.expectedApp)
                    assertEquals(role, denied.actualRole)
                }
            }
        }
    }

    @Test
    fun roleGateDoesNotBlockInactiveAccountsYetInPart23() {
        val inactiveParty = UserProfile(
            uid = "uid-inactive",
            email = "inactive@synnera.example",
            name = "Inactive Party",
            role = UserRole.PARTY,
            status = AccountStatus.INACTIVE,
            phone = null,
            company = null,
        )
        assertEquals(RoleGateResult.Allowed, RoleGate.evaluate(SynneraAppType.PARTY, inactiveParty))
    }
}
