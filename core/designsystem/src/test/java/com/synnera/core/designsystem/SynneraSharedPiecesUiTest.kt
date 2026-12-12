package com.synnera.core.designsystem

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.synnera.core.designsystem.component.SynneraConfirmDialog
import com.synnera.core.designsystem.component.SynneraConfirmDialogStyle
import com.synnera.core.designsystem.component.SynneraCountBadge
import com.synnera.core.designsystem.component.SynneraFilterChipRow
import com.synnera.core.designsystem.component.SynneraFilterOption
import com.synnera.core.designsystem.component.SynneraTopBar
import com.synnera.core.designsystem.component.debounceSearchQuery
import com.synnera.core.designsystem.component.formatSynneraBadgeCount
import com.synnera.core.designsystem.theme.SynneraTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SynneraSharedPiecesUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun countBadgeHidesAtZeroAndShowsOneThroughNinetyNineAndOverflow() {
        assertNull(formatSynneraBadgeCount(0))
        assertNull(formatSynneraBadgeCount(-3))
        assertEquals("5", formatSynneraBadgeCount(5))
        assertEquals("99", formatSynneraBadgeCount(99))
        assertEquals("99+", formatSynneraBadgeCount(100))

        var count by mutableStateOf(0)

        composeRule.setContent {
            SynneraTheme {
                SynneraCountBadge(
                    count = count,
                    modifier = Modifier.testTag("test_count_badge"),
                )
            }
        }

        // Hidden at 0
        composeRule.onNodeWithTag("test_count_badge").assertDoesNotExist()

        // Shows 5
        composeRule.runOnIdle { count = 5 }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("test_count_badge").assertIsDisplayed()
        composeRule.onNodeWithText("5").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("5 unread").assertIsDisplayed()

        // Shows 99
        composeRule.runOnIdle { count = 99 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("99").assertIsDisplayed()

        // Shows 99+ at 100
        composeRule.runOnIdle { count = 100 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("99+").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("99+ unread").assertIsDisplayed()
    }

    @Test
    fun topBarBellOverloadHidesBadgeAtZeroAndShowsCountWhenPositive() {
        var count by mutableStateOf(0)
        var bellClicks = 0

        composeRule.setContent {
            SynneraTheme {
                SynneraTopBar(
                    title = "Orders",
                    notificationCount = count,
                    notificationContentDescription = "Notifications",
                    onNotificationClick = { bellClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("synnera_top_bar_notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("synnera_top_bar_notifications_badge", useUnmergedTree = true)
            .assertDoesNotExist()

        composeRule.runOnIdle { count = 7 }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("synnera_top_bar_notifications_badge", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithText("7", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("synnera_top_bar_notifications").performClick()
        assertEquals(1, bellClicks)
    }

    @Test
    fun filterChipRowSupportsSingleAndMultiSelectionWithAccessibleTouchTargets() {
        var selectedSingle by mutableStateOf("all")
        var selectedMulti by mutableStateOf(setOf("ortho"))

        composeRule.setContent {
            SynneraTheme {
                androidx.compose.foundation.layout.Column {
                    SynneraFilterChipRow(
                        options = listOf(
                            SynneraFilterOption("all", "All"),
                            SynneraFilterOption("pending", "Pending"),
                            SynneraFilterOption("delivered", "Delivered"),
                        ),
                        selectedId = selectedSingle,
                        onSelect = { selectedSingle = it },
                    )
                    SynneraFilterChipRow(
                        options = listOf(
                            SynneraFilterOption("ortho", "Orthopedic"),
                            SynneraFilterOption("spring", "Spring"),
                        ),
                        selectedIds = selectedMulti,
                        onToggle = { id ->
                            selectedMulti = if (id in selectedMulti) {
                                selectedMulti - id
                            } else {
                                selectedMulti + id
                            }
                        },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("synnera_filter_chip_all")
            .assertIsSelected()
            .assertHeightIsAtLeast(48.dp)
        composeRule.onNodeWithTag("synnera_filter_chip_pending").assertIsNotSelected().performClick()
        composeRule.waitForIdle()

        assertEquals("pending", selectedSingle)
        composeRule.onNodeWithTag("synnera_filter_chip_pending").assertIsSelected()

        composeRule.onNodeWithTag("synnera_filter_chip_ortho").assertIsSelected()
        composeRule.onNodeWithTag("synnera_filter_chip_spring").performClick()
        composeRule.waitForIdle()
        assertEquals(setOf("ortho", "spring"), selectedMulti)
    }

    @Test
    fun destructiveConfirmDialogDisplaysDestructiveActionAndInvokesCallbacks() {
        var confirmed = 0
        var dismissed = 0

        composeRule.setContent {
            SynneraTheme {
                SynneraConfirmDialog(
                    title = "Cancel order?",
                    message = "This action cannot be undone.",
                    confirmText = "Cancel order",
                    cancelText = "Keep order",
                    style = SynneraConfirmDialogStyle.Destructive,
                    onConfirm = { confirmed++ },
                    onDismiss = { dismissed++ },
                )
            }
        }

        composeRule.onNodeWithTag("synnera_confirm_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("synnera_confirm_dialog_confirm_destructive")
            .assertIsDisplayed()
            .performClick()
        assertEquals(1, confirmed)

        composeRule.onNodeWithTag("synnera_confirm_dialog_cancel")
            .assertIsDisplayed()
            .performClick()
        assertEquals(1, dismissed)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun searchDebounceWaits300MsAndEmitsOnlyLatestQuery() = runTest {
        val input = MutableSharedFlow<String>()
        val emitted = mutableListOf<String>()

        val job = launch {
            input.debounceSearchQuery(delayMillis = 300L).collect { emitted += it }
        }
        runCurrent()

        input.emit("o")
        advanceTimeBy(100)
        input.emit("or")
        advanceTimeBy(100)
        input.emit("ortho")
        advanceTimeBy(299)
        runCurrent()
        assertEquals(emptyList<String>(), emitted)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("ortho"), emitted)

        job.cancel()
    }
}
