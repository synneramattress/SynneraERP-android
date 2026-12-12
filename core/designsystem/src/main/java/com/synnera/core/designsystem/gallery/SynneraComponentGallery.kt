package com.synnera.core.designsystem.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.synnera.core.designsystem.R
import com.synnera.core.designsystem.component.SynneraBottomBar
import com.synnera.core.designsystem.component.SynneraBottomBarItem
import com.synnera.core.designsystem.component.SynneraCard
import com.synnera.core.designsystem.component.SynneraConfirmDialog
import com.synnera.core.designsystem.component.SynneraConfirmDialogStyle
import com.synnera.core.designsystem.component.SynneraCountBadge
import com.synnera.core.designsystem.component.SynneraDangerButton
import com.synnera.core.designsystem.component.SynneraEmptyState
import com.synnera.core.designsystem.component.SynneraFilterChipRow
import com.synnera.core.designsystem.component.SynneraFilterOption
import com.synnera.core.designsystem.component.SynneraInfoDialog
import com.synnera.core.designsystem.component.SynneraKeyValueRow
import com.synnera.core.designsystem.component.SynneraLanguagePickerDialog
import com.synnera.core.designsystem.component.SynneraPlaceholderDestination
import com.synnera.core.designsystem.component.SynneraPrimaryButton
import com.synnera.core.designsystem.component.SynneraResultContent
import com.synnera.core.designsystem.component.SynneraScreen
import com.synnera.core.designsystem.component.SynneraSearchField
import com.synnera.core.designsystem.component.SynneraSecondaryButton
import com.synnera.core.designsystem.component.SynneraSectionHeader
import com.synnera.core.designsystem.component.SynneraStatusBadge
import com.synnera.core.designsystem.component.SynneraStatusType
import com.synnera.core.designsystem.component.SynneraTextButton
import com.synnera.core.designsystem.component.SynneraTextField
import com.synnera.core.designsystem.component.SynneraTopBar
import com.synnera.core.designsystem.component.SynneraTopBarAction
import com.synnera.core.designsystem.component.displayLabel
import com.synnera.core.designsystem.component.rememberDebouncedSearchQuery
import com.synnera.core.designsystem.theme.SynneraTheme
import com.synnera.core.domain.AppLanguage
import com.synnera.core.domain.SynneraFormatters
import com.synnera.core.domain.SynneraResult
import com.synnera.core.domain.TextSearchMatcher
import java.time.Instant

/**
 * Test-only interactive showcase of every shared Synnera design system component.
 * Accessible only when running in the Test environment.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SynneraComponentGallery(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = SynneraTheme.spacing

    var buttonTapCount by rememberSaveable { mutableIntStateOf(0) }
    var cardTapCount by rememberSaveable { mutableIntStateOf(0) }
    var nameInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("Synnera123") }
    var notesInput by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("Orthopedic") }
    var resultMode by rememberSaveable { mutableIntStateOf(0) } // 0=Loading, 1=Error, 2=Success
    var emptyActionCount by rememberSaveable { mutableIntStateOf(0) }
    var dialogStatus by rememberSaveable { mutableStateOf("No dialog action yet") }
    var showStandardConfirm by remember { mutableStateOf(false) }
    var showDangerConfirm by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedGalleryTab by rememberSaveable { mutableStateOf("home") }
    var topBarTapMessage by rememberSaveable { mutableStateOf("No top bar action tapped yet") }
    var galleryLanguage by rememberSaveable { mutableStateOf(AppLanguage.SYSTEM) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var selectedStatusFilter by rememberSaveable { mutableStateOf("all") }
    var selectedMultiFilters by remember { mutableStateOf(setOf("ortho")) }
    var galleryFilterQuery by rememberSaveable { mutableStateOf("") }
    val debouncedGalleryQuery by rememberDebouncedSearchQuery(galleryFilterQuery)

    val activeResult: SynneraResult<String> = when (resultMode) {
        0 -> SynneraResult.Loading
        1 -> SynneraResult.Error(message = "Could not load sample data. Tap Retry to recover.")
        else -> SynneraResult.Success("Sample data loaded cleanly via SynneraResultContent.")
    }

    SynneraScreen(
        title = "Component gallery",
        onBackClick = onBackClick,
        modifier = modifier.testTag("component_gallery_screen"),
    ) {
        // 1. Buttons
        SynneraSectionHeader(
            title = "Buttons",
            actionText = "Reset ($buttonTapCount)",
            onActionClick = { buttonTapCount = 0 },
        )
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                Text(
                    text = "Enabled taps: $buttonTapCount",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SynneraPrimaryButton(
                    text = "Primary button (full width)",
                    onClick = { buttonTapCount++ },
                    fullWidth = true,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    SynneraSecondaryButton(text = "Secondary", onClick = { buttonTapCount++ })
                    SynneraTextButton(text = "Text", onClick = { buttonTapCount++ })
                    SynneraDangerButton(text = "Danger", onClick = { buttonTapCount++ })
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Disabled states",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    SynneraPrimaryButton(text = "Primary", onClick = {}, enabled = false)
                    SynneraSecondaryButton(text = "Secondary", onClick = {}, enabled = false)
                    SynneraTextButton(text = "Text", onClick = {}, enabled = false)
                    SynneraDangerButton(text = "Danger", onClick = {}, enabled = false)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Loading states (clicks blocked)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    SynneraPrimaryButton(text = "Saving", onClick = { buttonTapCount++ }, loading = true)
                    SynneraSecondaryButton(text = "Syncing", onClick = { buttonTapCount++ }, loading = true)
                    SynneraDangerButton(text = "Deleting", onClick = { buttonTapCount++ }, loading = true)
                }
            }
        }

        // 2. Text inputs
        SynneraSectionHeader(title = "Text inputs")
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                SynneraSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                )
                SynneraTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = "Party name",
                    hint = "Enter dealer or shop name",
                    supportingText = "Supports single-line text input",
                )
                SynneraTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = "Password",
                    isPassword = true,
                    supportingText = "Tap the eye icon to show or hide",
                )
                SynneraTextField(
                    value = "",
                    onValueChange = {},
                    label = "Phone number",
                    keyboardType = KeyboardType.Phone,
                    errorText = "Please enter a valid 10-digit mobile number",
                )
                SynneraTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = "Delivery notes",
                    hint = "Multi-line remarks",
                    singleLine = false,
                    maxLines = 3,
                )
            }
        }

        // 3. Cards & key-value rows
        SynneraSectionHeader(title = "Cards and key-value rows")
        SynneraCard(onClick = { cardTapCount++ }) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                Text(
                    text = "Clickable card (tapped $cardTapCount times)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                SynneraKeyValueRow(
                    label = "Distributor",
                    value = "Synnera Mattress LLP, Morbi",
                )
                SynneraKeyValueRow(
                    label = "Long wrapped label example",
                    value = "Wraps cleanly on narrow screens and large font sizes without clipping",
                )
            }
        }

        // 4. Status badges
        SynneraSectionHeader(title = "Status badges")
        SynneraCard {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.small),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                SynneraStatusBadge(text = "Success", type = SynneraStatusType.Success)
                SynneraStatusBadge(text = "Warning", type = SynneraStatusType.Warning)
                SynneraStatusBadge(text = "Info", type = SynneraStatusType.Info)
                SynneraStatusBadge(text = "Error", type = SynneraStatusType.Error)
                SynneraStatusBadge(text = "Neutral", type = SynneraStatusType.Neutral)
                SynneraStatusBadge(text = "Gold", type = SynneraStatusType.Gold)
            }
        }

        // 5. State screens
        SynneraSectionHeader(title = "State screens")
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    SynneraSecondaryButton(text = "Loading", onClick = { resultMode = 0 })
                    SynneraSecondaryButton(text = "Error", onClick = { resultMode = 1 })
                    SynneraSecondaryButton(text = "Content", onClick = { resultMode = 2 })
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SynneraResultContent(
                    result = activeResult,
                    onRetry = { resultMode = 2 },
                ) { loadedText ->
                    Text(
                        text = loadedText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SynneraEmptyState(
                    title = "No items yet",
                    message = "Empty state preview. Action taps: $emptyActionCount",
                    actionLabel = "Refresh",
                    onAction = { emptyActionCount++ },
                )
            }
        }

        // 6. Dialogs
        SynneraSectionHeader(title = "Dialogs")
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                Text(
                    text = dialogStatus,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.small),
                    verticalArrangement = Arrangement.spacedBy(spacing.small),
                ) {
                    SynneraPrimaryButton(
                        text = "Confirm dialog",
                        onClick = { showStandardConfirm = true },
                    )
                    SynneraDangerButton(
                        text = "Danger dialog",
                        onClick = { showDangerConfirm = true },
                    )
                    SynneraSecondaryButton(
                        text = "Info dialog",
                        onClick = { showInfoDialog = true },
                    )
                }
            }
        }

        // 7. Navigation bars & placeholder destination
        SynneraSectionHeader(title = "Navigation bars & placeholders")
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                Text(
                    text = topBarTapMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SynneraTopBar(
                    title = "Preview bar",
                    actions = listOf(
                        SynneraTopBarAction(
                            id = "notifications",
                            iconRes = R.drawable.ic_synnera_notifications,
                            contentDescription = "Notifications",
                            showBadge = true,
                            onClick = { topBarTapMessage = "Notifications tapped" },
                        ),
                        SynneraTopBarAction(
                            id = "profile",
                            iconRes = R.drawable.ic_synnera_profile,
                            contentDescription = "Profile",
                            onClick = { topBarTapMessage = "Profile tapped" },
                        ),
                    ),
                )
                SynneraBottomBar(
                    items = listOf(
                        SynneraBottomBarItem(
                            id = "home",
                            label = "Home",
                            iconRes = R.drawable.ic_synnera_home,
                            selected = selectedGalleryTab == "home",
                            onClick = { selectedGalleryTab = "home" },
                        ),
                        SynneraBottomBarItem(
                            id = "orders",
                            label = "Orders",
                            iconRes = R.drawable.ic_synnera_orders,
                            selected = selectedGalleryTab == "orders",
                            onClick = { selectedGalleryTab = "orders" },
                        ),
                        SynneraBottomBarItem(
                            id = "new",
                            label = "New",
                            iconRes = R.drawable.ic_synnera_add,
                            selected = selectedGalleryTab == "new",
                            isPrimaryAction = true,
                            onClick = { selectedGalleryTab = "new" },
                        ),
                        SynneraBottomBarItem(
                            id = "designs",
                            label = "Designs",
                            iconRes = R.drawable.ic_synnera_designs,
                            selected = selectedGalleryTab == "designs",
                            onClick = { selectedGalleryTab = "designs" },
                        ),
                        SynneraBottomBarItem(
                            id = "more",
                            label = "More",
                            iconRes = R.drawable.ic_synnera_more,
                            selected = selectedGalleryTab == "more",
                            onClick = { selectedGalleryTab = "more" },
                        ),
                    ),
                )
            }
        }
        SynneraPlaceholderDestination(
            title = "Sample destination ($selectedGalleryTab)",
            partReference = "Phase 4",
        )

        // 8. Language, Count Badges, Filter Chips, Debounced Search & Formatters
        SynneraSectionHeader(title = "Language, badges, filters & formatters")
        SynneraCard {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
                SynneraKeyValueRow(
                    label = "Selected language",
                    value = galleryLanguage.displayLabel(),
                )
                SynneraSecondaryButton(
                    text = "Open language picker",
                    onClick = { showLanguagePicker = true },
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Badges:", style = MaterialTheme.typography.bodyMedium)
                    SynneraCountBadge(count = 0)
                    SynneraCountBadge(count = 5)
                    SynneraCountBadge(count = 99)
                    SynneraCountBadge(count = 120)
                }

                SynneraTopBar(
                    title = "Bell count preview",
                    notificationCount = 5,
                    notificationContentDescription = "Notifications",
                    onNotificationClick = { topBarTapMessage = "Count bell tapped" },
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SynneraFilterChipRow(
                    options = listOf(
                        SynneraFilterOption("all", "All"),
                        SynneraFilterOption("pending", "Pending"),
                        SynneraFilterOption("dispatched", "Dispatched"),
                        SynneraFilterOption("delivered", "Delivered"),
                    ),
                    selectedId = selectedStatusFilter,
                    onSelect = { selectedStatusFilter = it },
                )

                SynneraFilterChipRow(
                    options = listOf(
                        SynneraFilterOption("ortho", "Orthopedic"),
                        SynneraFilterOption("foam", "Memory Foam"),
                        SynneraFilterOption("spring", "Pocket Spring"),
                    ),
                    selectedIds = selectedMultiFilters,
                    onToggle = { id ->
                        selectedMultiFilters = if (id in selectedMultiFilters) {
                            selectedMultiFilters - id
                        } else {
                            selectedMultiFilters + id
                        }
                    },
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                val sampleCatalog = listOf(
                    "Synnera Ortho Plus",
                    "Synnera Pocket Spring",
                    "स्प्रिंग मैट्रेस",
                    "સ્પ્રિંગ ગાદલું",
                )
                SynneraSearchField(
                    query = galleryFilterQuery,
                    onQueryChange = { galleryFilterQuery = it },
                    placeholder = "Filter catalog (300 ms debounce)",
                )
                val matchedItems = TextSearchMatcher.filterList(sampleCatalog, debouncedGalleryQuery) { it }
                Text(
                    text = "Matches (${matchedItems.size}): ${matchedItems.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                val sampleInstant = Instant.parse("2026-12-12T11:09:00Z") // 04:39 pm IST
                SynneraKeyValueRow(
                    label = "Date",
                    value = SynneraFormatters.formatDate(sampleInstant),
                )
                SynneraKeyValueRow(
                    label = "Date & time",
                    value = SynneraFormatters.formatDateTime(sampleInstant),
                )
                SynneraKeyValueRow(
                    label = "Amount (INR)",
                    value = SynneraFormatters.formatAmountInr(123456.50),
                )
                SynneraKeyValueRow(
                    label = "Indian number",
                    value = SynneraFormatters.formatNumber(1234567L),
                )
            }
        }
    }

    if (showLanguagePicker) {
        SynneraLanguagePickerDialog(
            selectedLanguage = galleryLanguage,
            onSelectLanguage = { galleryLanguage = it },
            onDismiss = { showLanguagePicker = false },
        )
    }

    if (showStandardConfirm) {
        SynneraConfirmDialog(
            title = "Confirm action",
            message = "This demonstrates the standard Synnera confirmation dialog.",
            onConfirm = {
                dialogStatus = "Standard dialog confirmed"
                showStandardConfirm = false
            },
            onDismiss = {
                dialogStatus = "Standard dialog cancelled"
                showStandardConfirm = false
            },
        )
    }

    if (showDangerConfirm) {
        SynneraConfirmDialog(
            title = "Delete draft?",
            message = "This demonstrates the destructive confirmation dialog style.",
            confirmText = "Delete",
            style = SynneraConfirmDialogStyle.Destructive,
            onConfirm = {
                dialogStatus = "Dangerous dialog confirmed"
                showDangerConfirm = false
            },
            onDismiss = {
                dialogStatus = "Dangerous dialog cancelled"
                showDangerConfirm = false
            },
        )
    }

    if (showInfoDialog) {
        SynneraInfoDialog(
            title = "Synnera Design System",
            message = "All shared components follow Light, Dark, and System Default themes.",
            onDismiss = {
                dialogStatus = "Info dialog closed"
                showInfoDialog = false
            },
        )
    }
}
