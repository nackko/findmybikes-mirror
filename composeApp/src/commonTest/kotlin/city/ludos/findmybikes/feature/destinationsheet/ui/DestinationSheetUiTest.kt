/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.design.component.SEARCH_FIELD_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DESTINATION_SHEET_CONTENT_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SEARCH_RESULT_ITEM_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SEARCH_RESULT_LIST_TAG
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
            val searchFieldState = TextFieldState()

            setContent {
                DestinationSheetUi(
                    // state
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    // callbacks
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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
            val searchFieldState = TextFieldState()

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = {},
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onKeyboardVisibilityChanged = { isVisible -> calls.add(isVisible) },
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
    fun `search field typing updates searchFieldState`() =
        runComposeUiTest {
            val searchFieldState = TextFieldState()

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = true,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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
            assertEquals("velo", searchFieldState.text.toString(), "Expected typed value to reach searchFieldState")
        }

    @Test
    fun `search field clicks report focus changes`() =
        runComposeUiTest {
            val focusEvents = mutableListOf<Boolean>()
            val searchFieldState = TextFieldState()

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = true,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = { isFocused -> focusEvents.add(isFocused) },
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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
            assertTrue(focusEvents.any { isFocused -> isFocused }, "Expected at least one focus=true event")
        }

    @Test
    fun `uiEventFlow ClearFocus is collected without crash`() =
        runComposeUiTest {
            val flow = MutableSharedFlow<DestinationSheetUiEvent>(extraBufferCapacity = 1)
            val searchFieldState = TextFieldState()

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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

    // -----------------------
    // New tests for results list and "add to favorite" button
    // -----------------------

    @Test
    fun `search results list renders items with expected tags`() =
        runComposeUiTest {
            val searchFieldState = TextFieldState()
            val results =
                listOf(
                    SearchResultUiModel.Result(
                        id = "sr1",
                        title = "First",
                        subtitle = "First sub",
                        isAddToFavoriteButtonVisible = true,
                    ),
                    SearchResultUiModel.Result(
                        id = "sr2",
                        title = "Second",
                        subtitle = "Second sub",
                        isAddToFavoriteButtonVisible = false,
                    ),
                )

            setContent {
                DestinationSheetUi(
                    // state
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = results,
                    // callbacks
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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
                )
            }

            onNodeWithTag(SEARCH_RESULT_LIST_TAG).assertIsDisplayed()
            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:sr1").assertIsDisplayed()
            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:sr2").assertIsDisplayed()
        }

    @Test
    fun `clicking a search result item triggers onSearchResultClick with correct id`() =
        runComposeUiTest {
            var lastClicked: String? = null
            val searchFieldState = TextFieldState()
            val result =
                SearchResultUiModel.Result(
                    id = "sr-click",
                    title = "Clickable",
                    subtitle = "sub",
                    isAddToFavoriteButtonVisible = false,
                )

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = listOf(result),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = { searchResultId -> lastClicked = searchResultId },
                    onAddSearchResultToFavoriteClick = {},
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

            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:sr-click").performClick()
            waitForIdle()
            assertEquals("sr-click", lastClicked)
        }

    @Test
    fun `add-to-favorite button is shown when visible flag is true and invokes callback`() =
        runComposeUiTest {
            var addClicked: String? = null
            val searchFieldState = TextFieldState()
            val result =
                SearchResultUiModel.Result(
                    id = "sr-add",
                    title = "Addable",
                    subtitle = "sub",
                    isAddToFavoriteButtonVisible = true,
                )

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = listOf(result),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = { searchResultId -> addClicked = searchResultId },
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

            // Button is wrapped in AnimatedVisibility → should exist when visible = true
            onNodeWithTag(DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG).assertIsDisplayed()
            onNodeWithTag(DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG).performClick()
            waitForIdle()
            assertEquals("sr-add", addClicked)
        }

    @Test
    fun `add-to-favorite button is not composed when visible flag is false`() =
        runComposeUiTest {
            val searchFieldState = TextFieldState()
            val result =
                SearchResultUiModel.Result(
                    id = "sr-noadd",
                    title = "HiddenAdd",
                    subtitle = "sub",
                    isAddToFavoriteButtonVisible = false,
                )

            setContent {
                DestinationSheetUi(
                    searchFieldState = searchFieldState,
                    isSearchProgressIndicatorVisible = false,
                    isSearchFieldClearButtonVisible = false,
                    favoriteList = emptyList(),
                    isFavoriteListVisible = true,
                    isFavoriteListInEditMode = false,
                    searchResultList = listOf(result),
                    onSearchFieldClearButtonClick = {},
                    onSearchFieldFocusChange = {},
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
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

            // When AnimatedVisibility is false, the button should not be in the tree
            onNodeWithTag(DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG).assertDoesNotExist()
        }
}
