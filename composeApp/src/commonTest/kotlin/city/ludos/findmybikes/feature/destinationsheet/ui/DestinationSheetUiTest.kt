/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DESTINATION_SHEET_CONTENT_TAG
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DestinationSheetUiTest {
    @Test
    fun `renders destination sheet content root`() =
        runComposeUiTest {
            setContent {
                DestinationSheetUi(
                    // state
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    // callbacks
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldValueChange = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = {},
                    // plumbing
                    uiEventFlow = emptyFlow(),
                    sheetVisibleUsableHeightDp = 300.dp,
                    modifier = androidx.compose.ui.Modifier,
                )
            }

            onNodeWithTag(DESTINATION_SHEET_CONTENT_TAG).assertIsDisplayed()
        }

    @Test
    fun `keyboard visibility callback is invoked (false in test env)`() =
        runComposeUiTest {
            val calls = mutableListOf<Boolean>()

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldValueChange = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = { calls.add(it) },
                    uiEventFlow = emptyFlow(),
                    sheetVisibleUsableHeightDp = 300.dp,
                )
            }

            waitForIdle()
            assertTrue(calls.isNotEmpty(), "Expected onKeyboardVisibilityChanged to be called at least once")
            // In compose-test env, IME bottom inset is 0 → not visible
            assertEquals(false, calls.last(), "Expected last onKeyboardVisibilityChanged(false)")
        }

    @Test
    fun `search field typing triggers onSearchFieldValueChange`() =
        runComposeUiTest {
            var lastText: String? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = true,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldValueChange = { lastText = it },
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = {},
                    uiEventFlow = emptyFlow(),
                    sheetVisibleUsableHeightDp = 300.dp,
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("velo")
            waitForIdle()
            assertEquals("velo", lastText, "Expected onSearchFieldValueChange to receive typed value")
        }

    @Test
    fun `search field clicks report focus changes`() =
        runComposeUiTest {
            val focusEvents = mutableListOf<Boolean>()

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = true,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldValueChange = {},
                    onSearchFieldFocusChange = { focusEvents.add(it) },
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = {},
                    uiEventFlow = emptyFlow(),
                    sheetVisibleUsableHeightDp = 300.dp,
                )
            }

            // Clicking the field should cause it to become focused at least once
            onNodeWithTag(SEARCH_FIELD_TAG).performClick()
            waitForIdle()
            assertTrue(focusEvents.isNotEmpty(), "Expected onSearchFieldFocusChange to be called")
            // We can't guarantee exact sequence in test env, but ensure a 'true' focus event happened.
            assertTrue(focusEvents.any { it }, "Expected at least one focus=true event")
        }

    @Test
    fun `uiEventFlow ClearFocus is collected without crash`() =
        runComposeUiTest {
            val flow = MutableSharedFlow<DestinationSheetUiEvent>(extraBufferCapacity = 1)

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldValueChange = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = {},
                    uiEventFlow = flow,
                    sheetVisibleUsableHeightDp = 300.dp,
                )
            }

            runOnIdle { flow.tryEmit(DestinationSheetUiEvent.ClearFocus) }
            waitForIdle()
            assertTrue(true) // no crash == pass
        }
}
