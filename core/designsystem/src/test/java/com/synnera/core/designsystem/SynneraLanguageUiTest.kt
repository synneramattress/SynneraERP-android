package com.synnera.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.synnera.core.designsystem.component.SynneraLanguagePickerDialog
import com.synnera.core.designsystem.component.SynneraLocalizedContent
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SynneraLanguageUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun languagePickerMarksCurrentChoiceAndReturnsSelectedLanguage() {
        var picked: AppLanguage? = null
        var dismissed = false

        composeRule.setContent {
            SynneraTheme {
                SynneraLanguagePickerDialog(
                    selectedLanguage = AppLanguage.HINDI,
                    onSelectLanguage = { picked = it },
                    onDismiss = { dismissed = true },
                )
            }
        }

        composeRule.onNodeWithTag("synnera_language_option_system").assertIsNotSelected()
        composeRule.onNodeWithTag("synnera_language_option_en").assertIsNotSelected()
        composeRule.onNodeWithTag("synnera_language_option_hi").assertIsSelected()
        composeRule.onNodeWithTag("synnera_language_option_gu").assertIsNotSelected()

        // Native scripts are always visible
        composeRule.onNodeWithText("English").assertIsDisplayed()
        composeRule.onNodeWithText("हिन्दी (Hindi)").assertIsDisplayed()
        composeRule.onNodeWithText("ગુજરાતી (Gujarati)").assertIsDisplayed()

        composeRule.onNodeWithTag("synnera_language_option_gu").performClick()
        composeRule.waitForIdle()

        assertEquals(AppLanguage.GUJARATI, picked)
        assertEquals(true, dismissed)
    }

    @Test
    fun switchingLanguageImmediatelyRedrawsLocalizedStringResources() {
        var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)

        composeRule.setContent {
            SynneraLocalizedContent(
                language = currentLanguage,
                systemLanguageTag = "fr-FR",
            ) {
                SynneraTheme {
                    Text(text = stringResource(id = R.string.label_language))
                }
            }
        }

        composeRule.onNodeWithText("Language").assertIsDisplayed()

        composeRule.runOnIdle { currentLanguage = AppLanguage.HINDI }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("भाषा").assertIsDisplayed()

        composeRule.runOnIdle { currentLanguage = AppLanguage.GUJARATI }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ભાષા").assertIsDisplayed()

        // System default with unsupported phone language ("fr-FR") falls back to English
        composeRule.runOnIdle { currentLanguage = AppLanguage.SYSTEM }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Language").assertIsDisplayed()
    }
}
