package com.synnera.core.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.synnera.core.designsystem.theme.SynneraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LoginScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun typingEmailAndPasswordUpdatesState() {
        var state by mutableStateOf(LoginUiState())

        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    environmentLabel = "Test",
                    uiState = state,
                    onEmailChange = { state = state.copy(email = it) },
                    onPasswordChange = { state = state.copy(password = it) },
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                )
            }
        }

        composeRule.onNodeWithTag("login_email_field").performScrollTo().performTextInput("party@synnera.in")
        composeRule.onNodeWithTag("login_password_field").performScrollTo().performTextInput("pass1234")
        composeRule.waitForIdle()

        assertEquals("party@synnera.in", state.email)
        assertEquals("pass1234", state.password)
    }

    @Test
    fun passwordShowHideToggleUpdatesAccessibilityLabel() {
        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    uiState = LoginUiState(password = "secret"),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Show password").assertIsDisplayed()
        composeRule.onNodeWithTag("login_password_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Hide password").assertIsDisplayed()
    }

    @Test
    fun errorBannerAndFieldErrorsDisplayCorrectly() {
        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    uiState = LoginUiState(
                        emailError = LoginFieldError.EMAIL_INVALID,
                        passwordError = LoginFieldError.PASSWORD_REQUIRED,
                        errorMessage = LoginMessageKey.INVALID_CREDENTIALS,
                    ),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                )
            }
        }

        composeRule.onNodeWithTag("login_error_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            "Invalid email or password. If you do not have an account, please contact Synnera Admin.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Please enter a valid email address.").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Please enter your password.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun buttonsAreDisabledWhileLoading() {
        var loginClicks = 0
        var forgotClicks = 0

        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    uiState = LoginUiState(
                        email = "party@synnera.in",
                        password = "secret",
                        isLoading = true,
                    ),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = { loginClicks++ },
                    onForgotPasswordClick = { forgotClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("login_submit_button")
            .performScrollTo()
            .assertIsNotEnabled()
            .performClick()
        composeRule.onNodeWithTag("login_forgot_password_button")
            .performScrollTo()
            .assertIsNotEnabled()
            .performClick()
        composeRule.waitForIdle()

        assertEquals(0, loginClicks)
        assertEquals(0, forgotClicks)
    }

    @Test
    fun passwordResetConfirmationBannerDisplays() {
        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    uiState = LoginUiState(
                        email = "party@synnera.in",
                        infoMessage = LoginMessageKey.PASSWORD_RESET_SENT,
                    ),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                )
            }
        }

        composeRule.onNodeWithTag("login_info_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(
            "If this email is registered, a password reset link has been sent. Check your inbox.",
        ).assertIsDisplayed()
    }

    @Test
    fun languageButtonDisplaysAndTriggersCallback() {
        var languageClicks = 0

        composeRule.setContent {
            SynneraTheme {
                LoginScreen(
                    appName = "Synnera Party (Test)",
                    uiState = LoginUiState(),
                    onEmailChange = {},
                    onPasswordChange = {},
                    onLoginClick = {},
                    onForgotPasswordClick = {},
                    currentLanguageLabel = "English",
                    onLanguageClick = { languageClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("login_language_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        assertEquals(1, languageClicks)
    }
}
