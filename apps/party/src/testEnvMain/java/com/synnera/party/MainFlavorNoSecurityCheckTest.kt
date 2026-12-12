package com.synnera.party

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AccessDecision
import com.synnera.core.domain.AccessGuard
import com.synnera.core.domain.AccountStatus
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.party.feature.auth.ui.PartyReadyContent
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verifies that the Main flavor of Synnera Party contains zero Security check code,
 * zero Security check screens, and zero Security check entry buttons.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MainFlavorNoSecurityCheckTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun mainFlavorClasspathExcludesSecurityCheckClasses() {
        val forbiddenClasses = listOf(
            "com.synnera.party.feature.securitycheck.ui.SecurityCheckScreenKt",
            "com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckViewModel",
            "com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckUiState",
        )
        for (className in forbiddenClasses) {
            val missing = try {
                Class.forName(className)
                false
            } catch (_: ClassNotFoundException) {
                true
            }
            assertTrue("Main flavor must not include $className", missing)
        }
    }

    @Test
    fun mainFlavorSignedInContentHasNoSecurityCheckEntryButton() {
        val profile = UserProfile(
            uid = "party-main-1",
            email = "dealer@synnera.in",
            name = "Dealer One",
            role = UserRole.PARTY,
            status = AccountStatus.ACTIVE,
            phone = null,
            company = null,
        )
        val access = (AccessGuard.evaluate(SynneraAppType.PARTY, profile) as AccessDecision.Allowed).access
        val appInfo = SynneraAppInfo(
            appName = "Synnera Party",
            applicationId = "com.synnera.party",
            environment = SynneraEnvironment.MAIN,
            versionName = "0.2.0",
            versionCode = 10,
        )

        composeRule.setContent {
            SynneraTheme {
                PartyReadyContent(
                    appInfo = appInfo,
                    access = access,
                    backendProjectId = "mattress-order-pwa-87085",
                    onSignOutClick = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_security_check_entry_button").assertDoesNotExist()
        composeRule.onNodeWithText("Security check (Test only)").assertDoesNotExist()

        composeRule.onNodeWithTag("party_top_bar_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_profile_sign_out_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("party_security_check_entry_button").assertDoesNotExist()
        composeRule.onNodeWithText("Security check (Test only)").assertDoesNotExist()
    }
}
