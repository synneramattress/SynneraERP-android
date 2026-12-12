package com.synnera.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsSelected
import com.synnera.core.designsystem.component.SynneraBottomBar
import com.synnera.core.designsystem.component.SynneraBottomBarItem
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraConfirmDialog
import com.synnera.core.designsystem.component.SynneraDangerButton
import com.synnera.core.designsystem.component.SynneraEmptyState
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraResultContent
import com.synnera.core.designsystem.component.SynneraScreen
import com.synnera.core.designsystem.component.SynneraSearchField
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.component.SynneraTextButton
import com.synnera.core.designsystem.component.SynneraTextField
import com.synnera.core.designsystem.component.SynneraTopBar
import com.synnera.core.designsystem.component.SynneraTopBarAction
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.SynneraAppInfo
import com.synnera.core.domain.SynneraEnvironment
import com.synnera.core.domain.SynneraResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SynneraComponentsUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun enabledButtonsClickWhileDisabledAndLoadingButtonsBlockClicks() {
        var enabledClicks = 0
        var disabledClicks = 0
        var loadingClicks = 0

        composeTestRule.setContent {
            SynneraTheme {
                Column {
                    SynneraPrimaryButton(
                        text = "Primary Action",
                        onClick = { enabledClicks++ },
                        modifier = Modifier.testTag("btn_enabled"),
                    )
                    SynneraSecondaryButton(
                        text = "Disabled Action",
                        onClick = { disabledClicks++ },
                        enabled = false,
                        modifier = Modifier.testTag("btn_disabled"),
                    )
                    SynneraDangerButton(
                        text = "Loading Action",
                        onClick = { loadingClicks++ },
                        loading = true,
                        modifier = Modifier.testTag("btn_loading"),
                    )
                    SynneraTextButton(
                        text = "Text Action",
                        onClick = { enabledClicks++ },
                        modifier = Modifier.testTag("btn_text"),
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_enabled").performClick()
        composeTestRule.onNodeWithTag("btn_text").performClick()
        composeTestRule.onNodeWithTag("btn_disabled").performClick()
        composeTestRule.onNodeWithTag("btn_loading").performClick()
        composeTestRule.waitForIdle()

        assertEquals(2, enabledClicks)
        assertEquals(0, disabledClicks)
        assertEquals(0, loadingClicks)
    }

    @Test
    fun textFieldDisplaysErrorTextClearly() {
        composeTestRule.setContent {
            SynneraTheme {
                SynneraTextField(
                    value = "abc",
                    onValueChange = {},
                    label = "Phone",
                    errorText = "Invalid phone number",
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Invalid phone number").assertIsDisplayed()
    }

    @Test
    fun searchFieldClearButtonClearsQuery() {
        var query by mutableStateOf("Mattress")

        composeTestRule.setContent {
            SynneraTheme {
                SynneraSearchField(
                    query = query,
                    onQueryChange = { query = it },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("Clear search").performClick()
        composeTestRule.waitForIdle()

        assertEquals("", query)
    }

    @Test
    fun resultContentTransitionsFromLoadingToErrorWithRetryToSuccessContent() {
        var state by mutableStateOf<SynneraResult<String>>(SynneraResult.Loading)
        var retried = false

        composeTestRule.setContent {
            SynneraTheme {
                SynneraResultContent(
                    result = state,
                    onRetry = {
                        retried = true
                        state = SynneraResult.Success("Loaded order summary")
                    },
                ) { data ->
                    Text(text = data)
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Loading…").assertIsDisplayed()

        composeTestRule.runOnIdle {
            state = SynneraResult.Error(message = "Failed to fetch orders")
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Failed to fetch orders").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").performClick()
        composeTestRule.waitForIdle()

        assertTrue(retried)
        composeTestRule.onNodeWithText("Loaded order summary").assertIsDisplayed()
    }

    @Test
    fun emptyStateActionButtonInvokesCallback() {
        var refreshed = false

        composeTestRule.setContent {
            SynneraTheme {
                SynneraEmptyState(
                    title = "No orders",
                    message = "Your orders will appear here.",
                    actionLabel = "Refresh",
                    onAction = { refreshed = true },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Refresh").performClick()
        composeTestRule.waitForIdle()

        assertTrue(refreshed)
    }

    @Test
    fun confirmDialogConfirmAndCancelCallbacksWork() {
        var confirmed = false
        var dismissed = false
        var showConfirm by mutableStateOf(true)
        var showCancelDialog by mutableStateOf(false)

        composeTestRule.setContent {
            SynneraTheme {
                if (showConfirm) {
                    SynneraConfirmDialog(
                        title = "Submit order?",
                        message = "Proceed with submitting this order.",
                        confirmText = "Submit",
                        cancelText = "Cancel",
                        onConfirm = {
                            confirmed = true
                            showConfirm = false
                        },
                        onDismiss = { showConfirm = false },
                    )
                }
                if (showCancelDialog) {
                    SynneraConfirmDialog(
                        title = "Delete draft?",
                        message = "This cannot be undone.",
                        confirmText = "Delete",
                        cancelText = "Keep",
                        isDangerous = true,
                        onConfirm = { showCancelDialog = false },
                        onDismiss = {
                            dismissed = true
                            showCancelDialog = false
                        },
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Submit").performClick()
        composeTestRule.waitForIdle()
        assertTrue(confirmed)

        composeTestRule.runOnIdle { showCancelDialog = true }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Keep").performClick()
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    fun interactiveTouchTargetsAreAtLeast48Dp() {
        composeTestRule.setContent {
            SynneraTheme {
                SynneraScreen(
                    title = "Targets",
                    onBackClick = {},
                ) {
                    SynneraPrimaryButton(
                        text = "Go",
                        onClick = {},
                        modifier = Modifier.testTag("target_primary"),
                    )
                    SynneraSecondaryButton(
                        text = "No",
                        onClick = {},
                        modifier = Modifier.testTag("target_secondary"),
                    )
                    SynneraTextButton(
                        text = "Ok",
                        onClick = {},
                        modifier = Modifier.testTag("target_text"),
                    )
                    SynneraDangerButton(
                        text = "Del",
                        onClick = {},
                        modifier = Modifier.testTag("target_danger"),
                    )
                    SynneraCard(
                        onClick = {},
                        modifier = Modifier.testTag("target_card"),
                    ) {
                        Text(text = "Tap me")
                    }
                    SynneraSearchField(
                        query = "A",
                        onQueryChange = {},
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        for (tag in listOf("target_primary", "target_secondary", "target_text", "target_danger", "target_card")) {
            composeTestRule.onNodeWithTag(tag)
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
        composeTestRule.onNodeWithContentDescription("Back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
        composeTestRule.onNodeWithContentDescription("Clear search")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }

    @Test
    fun placeholderScreenShowsComponentGalleryOnlyInTestEnvironment() {
        var env by mutableStateOf(SynneraEnvironment.MAIN)

        composeTestRule.setContent {
            SynneraTheme {
                FoundationPlaceholderScreen(
                    appInfo = SynneraAppInfo(
                        appName = "Synnera Party",
                        applicationId = "com.synnera.party",
                        environment = env,
                        versionName = "0.1.4",
                        versionCode = 4,
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("open_component_gallery_button").assertDoesNotExist()

        composeTestRule.runOnIdle { env = SynneraEnvironment.TEST }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("open_component_gallery_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("component_gallery_screen").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Back").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("foundation_placeholder_card").assertIsDisplayed()
    }

    @Test
    fun placeholderScreenShowsBackendProjectIdOrNotConnectedFallback() {
        var projectId by mutableStateOf<String?>(null)

        composeTestRule.setContent {
            SynneraTheme {
                FoundationPlaceholderScreen(
                    appInfo = SynneraAppInfo(
                        appName = "Synnera Party (Test)",
                        applicationId = "com.synnera.party.test",
                        environment = SynneraEnvironment.TEST,
                        versionName = "0.1.5",
                        versionCode = 5,
                    ),
                    backendProjectId = projectId,
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Backend project").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Not connected yet").performScrollTo().assertIsDisplayed()

        composeTestRule.runOnIdle { projectId = "synneraerp-test" }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("synneraerp-test").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun topBarDisplaysTitleBackAndBadgeReadyActionsWith48DpTargets() {
        var backClicks = 0
        var bellClicks = 0
        var profileClicks = 0

        composeTestRule.setContent {
            SynneraTheme {
                SynneraTopBar(
                    title = "Synnera Party",
                    onBackClick = { backClicks++ },
                    actions = listOf(
                        SynneraTopBarAction(
                            id = "bell",
                            iconRes = R.drawable.ic_synnera_notifications,
                            contentDescription = "Notifications",
                            showBadge = true,
                            testTag = "top_action_bell",
                            onClick = { bellClicks++ },
                        ),
                        SynneraTopBarAction(
                            id = "profile",
                            iconRes = R.drawable.ic_synnera_profile,
                            contentDescription = "Profile",
                            testTag = "top_action_profile",
                            onClick = { profileClicks++ },
                        ),
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Synnera Party").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeTestRule.onNodeWithTag("top_action_bell")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeTestRule.onNodeWithTag("top_action_profile")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, backClicks)
        assertEquals(1, bellClicks)
        assertEquals(1, profileClicks)
    }

    @Test
    fun bottomBarSwitchesSelectionAndEnforces48DpTouchTargetsIncludingCentreAction() {
        var selectedId by mutableStateOf("home")

        composeTestRule.setContent {
            SynneraTheme {
                SynneraBottomBar(
                    items = listOf(
                        SynneraBottomBarItem(
                            id = "home",
                            label = "Home",
                            iconRes = R.drawable.ic_synnera_home,
                            selected = selectedId == "home",
                            testTag = "tab_home",
                            onClick = { selectedId = "home" },
                        ),
                        SynneraBottomBarItem(
                            id = "new",
                            label = "New",
                            iconRes = R.drawable.ic_synnera_add,
                            selected = selectedId == "new",
                            isPrimaryAction = true,
                            testTag = "tab_new",
                            onClick = { selectedId = "new" },
                        ),
                        SynneraBottomBarItem(
                            id = "more",
                            label = "More",
                            iconRes = R.drawable.ic_synnera_more,
                            selected = selectedId == "more",
                            testTag = "tab_more",
                            onClick = { selectedId = "more" },
                        ),
                    ),
                )
            }
        }
        composeTestRule.waitForIdle()

        for (tag in listOf("tab_home", "tab_new", "tab_more")) {
            composeTestRule.onNodeWithTag(tag)
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
        composeTestRule.onNodeWithTag("tab_home").assertIsSelected()

        composeTestRule.onNodeWithTag("tab_new").performClick()
        composeTestRule.waitForIdle()

        assertEquals("new", selectedId)
        composeTestRule.onNodeWithTag("tab_new").assertIsSelected()
    }

    @Test
    fun placeholderDestinationShowsTitleDefaultMessageAndOptionalPartReference() {
        composeTestRule.setContent {
            SynneraTheme {
                SynneraPlaceholderDestination(
                    title = "Orders",
                    partReference = "Phase 4",
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Orders").assertIsDisplayed()
        composeTestRule.onNodeWithText("This screen comes in a later part").assertIsDisplayed()
        composeTestRule.onNodeWithText("Phase 4").assertIsDisplayed()
    }
}
