package com.synnera.core.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SessionScreensUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val partyAppInfo = SynneraAppInfo(
        appName = "Synnera Party (Test)",
        applicationId = "com.synnera.party.test",
        environment = SynneraEnvironment.TEST,
        versionName = "0.1.8",
        versionCode = 8,
    )

    @Test
    fun blockedNetworkScreenShowsMessageAndTriggersRetryAndSignOut() {
        var retryClicks = 0
        var signOutClicks = 0

        composeRule.setContent {
            SynneraTheme {
                SessionBlockedScreen(
                    appName = partyAppInfo.appName,
                    appType = SynneraAppType.PARTY,
                    reason = SessionBlockReason.NETWORK,
                    onRetryClick = { retryClicks++ },
                    onSignOutClick = { signOutClicks++ },
                    onBackToLoginClick = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "No internet connection. Please check your connection and try again.",
        ).performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("session_blocked_retry_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("session_blocked_sign_out_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, retryClicks)
        assertEquals(1, signOutClicks)
    }

    @Test
    fun blockedWrongAppScreenShowsPartyMessageAndBackToLoginAction() {
        var backClicks = 0

        composeRule.setContent {
            SynneraTheme {
                SessionBlockedScreen(
                    appName = partyAppInfo.appName,
                    appType = SynneraAppType.PARTY,
                    reason = SessionBlockReason.WRONG_APP,
                    onRetryClick = {},
                    onSignOutClick = {},
                    onBackToLoginClick = { backClicks++ },
                )
            }
        }

        composeRule.onNodeWithText(
            "This account is not a Party account. Please use the correct Synnera app for your role.",
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_blocked_retry_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_blocked_back_to_login_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, backClicks)
    }

    @Test
    fun blockedNotProvisionedScreenShowsPwaMessage() {
        composeRule.setContent {
            SynneraTheme {
                SessionBlockedScreen(
                    appName = partyAppInfo.appName,
                    appType = SynneraAppType.PARTY,
                    reason = SessionBlockReason.NOT_PROVISIONED,
                    onRetryClick = {},
                    onSignOutClick = {},
                    onBackToLoginClick = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "Your account is not provisioned in Synnera. Please contact Synnera Admin.",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun blockedInactiveScreenShowsRoleSpecificDeactivationMessage() {
        var backClicks = 0

        composeRule.setContent {
            SynneraTheme {
                SessionBlockedScreen(
                    appName = partyAppInfo.appName,
                    appType = SynneraAppType.PARTY,
                    reason = SessionBlockReason.ACCOUNT_INACTIVE,
                    blockedRole = UserRole.PARTY,
                    onRetryClick = {},
                    onSignOutClick = {},
                    onBackToLoginClick = { backClicks++ },
                )
            }
        }

        composeRule.onNodeWithText(
            "Your party account has been deactivated by Synnera Admin. Please contact Synnera for access.",
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("session_blocked_retry_button").assertDoesNotExist()
        composeRule.onNodeWithTag("session_blocked_back_to_login_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, backClicks)
    }

    @Test
    fun blockedInactiveScreenUsesSalespersonWordForSalesRole() {
        composeRule.setContent {
            SynneraTheme {
                SessionBlockedScreen(
                    appName = "Synnera Sales (Test)",
                    appType = SynneraAppType.SALES,
                    reason = SessionBlockReason.ACCOUNT_INACTIVE,
                    blockedRole = UserRole.SALESPERSON,
                    onRetryClick = {},
                    onSignOutClick = {},
                    onBackToLoginClick = {},
                )
            }
        }

        composeRule.onNodeWithText(
            "Your salesperson account has been deactivated by Synnera Admin. Please contact Synnera for access.",
        ).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun logoutConfirmationCancelKeepsUserSignedIn() {
        var signOutClicks = 0
        val profile = UserProfile(
            uid = "uid-1",
            email = "dealer@synnera.in",
            name = "Kiran Mehta",
            role = UserRole.PARTY,
            status = AccountStatus.ACTIVE,
            phone = null,
            company = null,
        )

        composeRule.setContent {
            SynneraTheme {
                SignedInAccountScreen(
                    appInfo = partyAppInfo,
                    profile = profile,
                    backendProjectId = "synneraerp-test",
                    noteText = "Dashboard comes in a later part",
                    onSignOutClick = { signOutClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("signed_in_sign_out_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign out?").assertIsDisplayed()
        composeRule.onNodeWithText("You will need to log in again to use Synnera.").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitForIdle()

        assertEquals(0, signOutClicks)
        composeRule.onNodeWithTag("signed_in_heading").assertIsDisplayed()
    }

    @Test
    fun logoutConfirmationConfirmSignsOut() {
        var signOutClicks = 0
        val profile = UserProfile(
            uid = "uid-1",
            email = "dealer@synnera.in",
            name = "Kiran Mehta",
            role = UserRole.PARTY,
            status = AccountStatus.ACTIVE,
            phone = null,
            company = null,
        )

        composeRule.setContent {
            SynneraTheme {
                SignedInAccountScreen(
                    appInfo = partyAppInfo,
                    profile = profile,
                    backendProjectId = "synneraerp-test",
                    noteText = "Dashboard comes in a later part",
                    onSignOutClick = { signOutClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("signed_in_heading").assertIsDisplayed()
        composeRule.onNodeWithText("Kiran Mehta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Party").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Dashboard comes in a later part").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("signed_in_sign_out_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign out?").assertIsDisplayed()
        composeRule.onAllNodesWithText("Sign out").onLast().performClick()
        composeRule.waitForIdle()

        assertEquals(1, signOutClicks)
    }

    @Test
    fun signedInScreenFallsBackToEmailWhenNameIsMissing() {
        val profile = UserProfile(
            uid = "uid-2",
            email = "noname@synnera.in",
            name = null,
            role = UserRole.PARTY,
            status = null,
            phone = null,
            company = null,
        )

        composeRule.setContent {
            SynneraTheme {
                SignedInAccountScreen(
                    appInfo = partyAppInfo,
                    profile = profile,
                    backendProjectId = "synneraerp-test",
                    noteText = "Dashboard comes in a later part",
                    onSignOutClick = {},
                )
            }
        }

        composeRule.onNodeWithText("noname@synnera.in").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Party").performScrollTo().assertIsDisplayed()
    }
}
