package com.synnera.party.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.synnera.core.auth.LoginUiState
import com.synnera.core.auth.SessionBlockReason
import com.synnera.core.auth.SessionUiState
import com.synnera.core.designsystem.component.SynneraLocalizedContent
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AccessDecision
import com.synnera.core.domain.AccessGuard
import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.core.domain.VerifiedSessionAccess
import com.synnera.party.feature.auth.ui.PartyAuthRoot
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PartyNavigationUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val partyAppInfo = SynneraAppInfo(
        appName = "Synnera Party (Test)",
        applicationId = "com.synnera.party.test",
        environment = SynneraEnvironment.TEST,
        versionName = "0.2.0",
        versionCode = 10,
    )

    private fun verifiedPartyAccess(
        uid: String = "uid-party-1",
        name: String = "Kiran Mehta",
        email: String = "kiran@synnera.in",
    ): VerifiedSessionAccess {
        val profile = UserProfile(
            uid = uid,
            email = email,
            name = name,
            role = UserRole.PARTY,
            status = AccountStatus.ACTIVE,
            phone = null,
            company = null,
        )
        return (AccessGuard.evaluate(SynneraAppType.PARTY, profile) as AccessDecision.Allowed).access
    }

    @Test
    fun bottomBarSwitchesTabsAndPreservesPerTabBackStackState() {
        val access = verifiedPartyAccess()

        composeRule.setContent {
            SynneraTheme {
                PartyNavHost(
                    appInfo = partyAppInfo,
                    access = access,
                    backendProjectId = "synneraerp-test",
                    onSignOutClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Starts on Home with welcome info
        composeRule.onNodeWithTag("party_bottom_tab_party_home").assertIsSelected()
        composeRule.onNodeWithText("Kiran Mehta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Party").performScrollTo().assertIsDisplayed()

        // Go to More -> Rates
        composeRule.onNodeWithTag("party_bottom_tab_party_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_more_item_party_rates").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_rates_screen").assertIsDisplayed()

        // Switch to Orders tab, then switch back to More -> Rates state must be preserved
        composeRule.onNodeWithTag("party_bottom_tab_party_orders").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_orders_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("party_bottom_tab_party_more").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_rates_screen").assertIsDisplayed()

        // Back from Rates returns to More
        composeRule.onNodeWithTag("synnera_top_bar_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_more_screen").assertIsDisplayed()
    }

    @Test
    fun moreScreenOpensRatesBrochureAnnouncementsAndProfilePlaceholders() {
        val access = verifiedPartyAccess()

        composeRule.setContent {
            SynneraTheme {
                PartyNavHost(
                    appInfo = partyAppInfo,
                    access = access,
                    backendProjectId = "synneraerp-test",
                    onSignOutClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("party_bottom_tab_party_more").performClick()
        composeRule.waitForIdle()

        val checks = listOf(
            "party_more_item_party_rates" to "party_rates_screen",
            "party_more_item_party_brochure" to "party_brochure_screen",
            "party_more_item_party_announcements" to "party_announcements_screen",
            "party_more_item_party_profile" to "party_profile_screen",
        )

        for ((itemTag, screenTag) in checks) {
            composeRule.onNodeWithTag(itemTag).performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag(screenTag).assertIsDisplayed()

            composeRule.onNodeWithTag("synnera_top_bar_back").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("party_more_screen").assertIsDisplayed()
        }
    }

    @Test
    fun topBarNotificationsBellAndProfileOpenPlaceholdersAndBackReturnsToParent() {
        val access = verifiedPartyAccess()

        composeRule.setContent {
            SynneraTheme {
                PartyNavHost(
                    appInfo = partyAppInfo,
                    access = access,
                    backendProjectId = "synneraerp-test",
                    onSignOutClick = {},
                )
            }
        }
        composeRule.waitForIdle()

        // Switch to Designs first so we prove Back returns to the exact parent tab
        composeRule.onNodeWithTag("party_bottom_tab_party_designs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_designs_screen").assertIsDisplayed()

        // Top bar Notifications bell
        composeRule.onNodeWithTag("party_top_bar_notifications").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_notifications_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("synnera_top_bar_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_designs_screen").assertIsDisplayed()

        // Top bar Profile shortcut
        composeRule.onNodeWithTag("party_top_bar_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_profile_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("synnera_top_bar_back").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_designs_screen").assertIsDisplayed()
    }

    @Test
    fun profilePlaceholderShowsSignOutWithConfirmationDialog() {
        var signOutClicks = 0
        val access = verifiedPartyAccess()

        composeRule.setContent {
            SynneraTheme {
                PartyNavHost(
                    appInfo = partyAppInfo,
                    access = access,
                    backendProjectId = "synneraerp-test",
                    onSignOutClick = { signOutClicks++ },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("party_top_bar_profile").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("party_profile_sign_out_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign out?").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitForIdle()
        assertEquals(0, signOutClicks)

        composeRule.onNodeWithTag("party_profile_sign_out_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Sign out").onLast().performClick()
        composeRule.waitForIdle()
        assertEquals(1, signOutClicks)
    }

    @Test
    fun navHostIsAbsentWhenSessionNotReadyAndDiscardsStateAcrossSignOutAndUserSwitch() {
        var sessionState by mutableStateOf<SessionUiState>(SessionUiState.Loading)

        composeRule.setContent {
            SynneraTheme {
                PartyAuthRoot(
                    appInfo = partyAppInfo,
                    backendProjectId = "synneraerp-test",
                    sessionState = sessionState,
                    loginUiState = LoginUiState(),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                    onRetrySessionClick = {},
                    onSignOutClick = { sessionState = SessionUiState.SignedOut },
                    onBackToLoginClick = { sessionState = SessionUiState.SignedOut },
                )
            }
        }
        composeRule.waitForIdle()

        // Not mounted while Loading
        composeRule.onNodeWithTag("party_nav_host").assertDoesNotExist()

        // Not mounted while SignedOut
        composeRule.runOnIdle { sessionState = SessionUiState.SignedOut }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_nav_host").assertDoesNotExist()

        // Not mounted while Blocked
        composeRule.runOnIdle {
            sessionState = SessionUiState.Blocked(SessionBlockReason.ACCOUNT_INACTIVE, UserRole.PARTY)
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_nav_host").assertDoesNotExist()

        // Ready for User A -> navigate away from Home to Orders
        val userA = verifiedPartyAccess(uid = "uid-user-a", name = "Dealer Alpha")
        composeRule.runOnIdle { sessionState = SessionUiState.Ready(userA) }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_nav_host").assertIsDisplayed()
        composeRule.onNodeWithTag("party_bottom_tab_party_orders").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_orders_screen").assertIsDisplayed()

        // Sign out and log in as User B -> must start fresh at Home with User B's name
        composeRule.runOnIdle { sessionState = SessionUiState.SignedOut }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_nav_host").assertDoesNotExist()

        val userB = verifiedPartyAccess(uid = "uid-user-b", name = "Dealer Beta")
        composeRule.runOnIdle { sessionState = SessionUiState.Ready(userB) }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("party_bottom_tab_party_home").assertIsSelected()
        composeRule.onNodeWithText("Dealer Beta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("party_orders_screen").assertDoesNotExist()
    }

    @Test
    fun switchingLanguageFromProfileImmediatelyUpdatesBottomBarAndStaysOnProfile() {
        var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)
        val access = verifiedPartyAccess()

        composeRule.setContent {
            SynneraLocalizedContent(
                language = currentLanguage,
                systemLanguageTag = "en-IN",
            ) {
                SynneraTheme {
                    PartyNavHost(
                        appInfo = partyAppInfo,
                        access = access,
                        backendProjectId = "synneraerp-test",
                        onSignOutClick = {},
                        currentLanguage = currentLanguage,
                        onLanguageSelected = { currentLanguage = it },
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Open Profile from top bar
        composeRule.onNodeWithTag("party_top_bar_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Orders").assertIsDisplayed()

        // Open Language picker from Profile and pick Hindi
        composeRule.onNodeWithTag("party_profile_language_row").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("synnera_language_option_hi").performClick()
        composeRule.waitForIdle()

        // Still on Profile and signed in; bottom bar & Profile labels immediately re-drew in Hindi
        composeRule.onNodeWithTag("party_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithText("ऑर्डर").assertIsDisplayed()
        composeRule.onNodeWithText("भाषा").performScrollTo().assertIsDisplayed()

        // Switch to Gujarati
        composeRule.onNodeWithTag("party_profile_language_row").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("synnera_language_option_gu").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("party_profile_screen").assertIsDisplayed()
        composeRule.onNodeWithText("ઓર્ડર").assertIsDisplayed()
        composeRule.onNodeWithText("ભાષા").performScrollTo().assertIsDisplayed()
    }
}
