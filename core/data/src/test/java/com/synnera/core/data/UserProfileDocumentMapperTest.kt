package com.synnera.core.data

import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.ProfileError
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.toProfileError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileDocumentMapperTest {

    @Test
    fun mapsAllFieldsWhenPresent() {
        val result = UserProfileDocumentMapper.map(
            uid = "uid-100",
            exists = true,
            data = mapOf(
                "email" to "dealer@synnera.in",
                "name" to "Ramesh Patel",
                "role" to "party",
                "status" to "ACTIVE",
                "phone" to "9876543210",
                "company" to "Patel Traders",
                "compensationType" to "COMMISSION",
            ),
        )

        assertTrue(result is SynneraResult.Success)
        val profile = (result as SynneraResult.Success).data
        assertEquals("uid-100", profile.uid)
        assertEquals("dealer@synnera.in", profile.email)
        assertEquals("Ramesh Patel", profile.name)
        assertEquals(UserRole.PARTY, profile.role)
        assertEquals(AccountStatus.ACTIVE, profile.status)
        assertEquals("9876543210", profile.phone)
        assertEquals("Patel Traders", profile.company)
        assertEquals("COMMISSION", profile.compensationType)
    }

    @Test
    fun handlesMissingOptionalFieldsAndAppliesDefaultCompensationType() {
        val result = UserProfileDocumentMapper.map(
            uid = "uid-200",
            exists = true,
            data = mapOf(
                "role" to "party",
            ),
            fallbackEmail = "fallback@synnera.in",
        )

        assertTrue(result is SynneraResult.Success)
        val profile = (result as SynneraResult.Success).data
        assertEquals("fallback@synnera.in", profile.email)
        assertNull(profile.name)
        assertNull(profile.status)
        assertNull(profile.phone)
        assertNull(profile.company)
        assertEquals(UserProfile.DEFAULT_COMPENSATION_TYPE, profile.compensationType)
    }

    @Test
    fun normalizesRoleInDifferentCasesAndLowercaseStatus() {
        val cases = listOf(
            "  Admin " to UserRole.ADMIN,
            "PARTY" to UserRole.PARTY,
            "SalesPerson" to UserRole.SALESPERSON,
            "  eMpLoYeE " to UserRole.EMPLOYEE,
        )

        for ((rawRole, expectedRole) in cases) {
            val result = UserProfileDocumentMapper.map(
                uid = "uid-case",
                exists = true,
                data = mapOf(
                    "role" to rawRole,
                    "status" to "inactive",
                    "compensationType" to "   ",
                ),
            )
            assertTrue("Expected success for rawRole=$rawRole", result is SynneraResult.Success)
            val profile = (result as SynneraResult.Success).data
            assertEquals(expectedRole, profile.role)
            assertEquals(AccountStatus.INACTIVE, profile.status)
            assertEquals("REGULAR_SALARY", profile.compensationType)
        }
    }

    @Test
    fun missingDocumentMapsToNotProvisioned() {
        val missing = UserProfileDocumentMapper.map(uid = "uid-1", exists = false, data = null)
        assertTrue(missing is SynneraResult.Error)
        assertEquals(ProfileError.NotProvisioned, (missing as SynneraResult.Error).toProfileError())

        val nullData = UserProfileDocumentMapper.map(uid = "uid-1", exists = true, data = null)
        assertTrue(nullData is SynneraResult.Error)
        assertEquals(ProfileError.NotProvisioned, (nullData as SynneraResult.Error).toProfileError())
    }

    @Test
    fun missingOrUnknownRoleMapsToUnrecognizedRole() {
        val missingRole = UserProfileDocumentMapper.map(
            uid = "uid-1",
            exists = true,
            data = mapOf("name" to "No Role"),
        )
        assertTrue(missingRole is SynneraResult.Error)
        assertEquals(ProfileError.UnrecognizedRole, (missingRole as SynneraResult.Error).toProfileError())

        val unknownRole = UserProfileDocumentMapper.map(
            uid = "uid-1",
            exists = true,
            data = mapOf("role" to "superadmin"),
        )
        assertTrue(unknownRole is SynneraResult.Error)
        assertEquals(ProfileError.UnrecognizedRole, (unknownRole as SynneraResult.Error).toProfileError())
    }
}
