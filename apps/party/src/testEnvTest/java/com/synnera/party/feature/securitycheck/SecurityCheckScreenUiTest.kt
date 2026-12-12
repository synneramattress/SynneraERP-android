package com.synnera.party.feature.securitycheck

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
import com.synnera.core.domain.SecurityProbeActual
import com.synnera.core.domain.SecurityProbeCatalog
import com.synnera.core.domain.SecurityProbeEvaluator
import com.synnera.core.domain.SecurityProbeExecution
import com.synnera.core.domain.SecurityProbeExpectation
import com.synnera.core.domain.SecurityProbeResult
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraAppType
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.UserProfile
import com.synnera.core.domain.UserRole
import com.synnera.party.feature.auth.ui.PartyReadyContent
import com.synnera.party.feature.securitycheck.ui.SecurityCheckScreen
import com.synnera.party.feature.securitycheck.viewmodel.SecurityCheckUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SecurityCheckScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allPassingResultsShowPassLabelsSummaryAndRunAgainButton() {
        var runAgainClicks = 0
        val executions = SecurityProbeCatalog.probesFor(UserRole.PARTY).map { probe ->
            val actual = when (probe.expected) {
                SecurityProbeExpectation.ALLOWED -> SecurityProbeActual.ALLOWED
                SecurityProbeExpectation.DENIED -> SecurityProbeActual.DENIED
            }
            SecurityProbeExecution(
                probe = probe,
                actual = actual,
                result = SecurityProbeEvaluator.evaluate(probe.expected, actual),
            )
        }

        composeRule.setContent {
            SynneraTheme {
                SecurityCheckScreen(
                    uiState = SecurityCheckUiState(
                        isRunning = false,
                        executions = executions,
                    ),
                    onRunAgainClick = { runAgainClicks++ },
                    onBackClick = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("All 7 checks passed").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("security_check_badge_own_user_profile").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("security_check_run_again_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertEquals(1, runAgainClicks)
    }

    @Test
    fun mixedResultsShowPassFailErrorLabelsAndAttentionSummary() {
        val probes = SecurityProbeCatalog.probesFor(UserRole.PARTY)
        val ownProfileProbe = probes.first { it.id == "own_user_profile" }
        val suppliersProbe = probes.first { it.id == "suppliers" }
        val paymentsProbe = probes.first { it.id == "payments" }

        val executions = listOf(
            SecurityProbeExecution(
                probe = ownProfileProbe,
                actual = SecurityProbeActual.ALLOWED,
                result = SecurityProbeResult.PASS,
            ),
            SecurityProbeExecution(
                probe = suppliersProbe,
                actual = SecurityProbeActual.ALLOWED,
                result = SecurityProbeResult.FAIL_UNEXPECTED_ALLOWED,
            ),
            SecurityProbeExecution(
                probe = paymentsProbe,
                actual = SecurityProbeActual.NETWORK_ERROR,
                result = SecurityProbeResult.ERROR_NETWORK,
            ),
        )

        composeRule.setContent {
            SynneraTheme {
                SecurityCheckScreen(
                    uiState = SecurityCheckUiState(
                        isRunning = false,
                        executions = executions,
                    ),
                    onRunAgainClick = {},
                    onBackClick = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("2 checks need attention").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("PASS").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ERROR").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Server allowed access that should be denied.")
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("security_check_badge_suppliers").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("security_check_badge_payments").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testFlavorReadyContentShowsSecurityCheckEntryButton() {
        val profile = UserProfile(
            uid = "party-uid-1",
            email = "dealer@synnera.in",
            name = "Dealer One",
            role = UserRole.PARTY,
            status = AccountStatus.ACTIVE,
            phone = null,
            company = null,
        )
        val access = (AccessGuard.evaluate(SynneraAppType.PARTY, profile) as AccessDecision.Allowed).access
        val appInfo = SynneraAppInfo(
            appName = "Synnera Party (Test)",
            applicationId = "com.synnera.party.test",
            environment = SynneraEnvironment.TEST,
            versionName = "0.2.0",
            versionCode = 10,
        )

        composeRule.setContent {
            SynneraTheme {
                PartyReadyContent(
                    appInfo = appInfo,
                    access = access,
                    backendProjectId = "synneraerp-test",
                    onSignOutClick = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_top_bar_profile").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("party_security_check_entry_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Security check (Test only)").performScrollTo().assertIsDisplayed()
    }
}
