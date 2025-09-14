/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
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
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = {},
                )
            }

            onNodeWithTag(DESTINATION_SHEET_CONTENT_TAG).assertIsDisplayed()
        }

    @Test
    fun `favorites visible (empty search, keyboard off) calls onSheetFullscreenChange(false)`() =
        runComposeUiTest {
            var received: Boolean? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false, // favorites visible
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = { received = it },
                )
            }

            waitForIdle()
            assertEquals(false, received, "Expected onSheetFullscreenChange(false) when favorites are visible")
        }

    @Test
    fun `non-empty search makes sheet fullscreen leads to onSheetFullscreenChange(true)`() =
        runComposeUiTest {
            var received: Boolean? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "bike",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = { received = it },
                )
            }

            waitForIdle()
            assertEquals(true, received, "Expected onSheetFullscreenChange(true) when search text is non-empty")
        }

    @Test
    fun `keyboard on makes sheet fullscreen leads to onSheetFullscreenChange(true)`() =
        runComposeUiTest {
            var received: Boolean? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = true, // fullscreen due to keyboard
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = { received = it },
                )
            }

            waitForIdle()
            assertEquals(true, received, "Expected onSheetFullscreenChange(true) when keyboard is on screen")
        }

    @Test
    fun `search field typing triggers onSearchFieldValueChange`() =
        runComposeUiTest {
            var lastText: String? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = { lastText = it },
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("velo")
            waitForIdle()
            assertEquals("velo", lastText, "Expected onSearchFieldValueChange to receive typed value")
        }

    @Test
    fun `uiEventFlow ClearFocus is collected without crash`() =
        runComposeUiTest {
            val flow = MutableSharedFlow<DestinationSheetUiEvent>(extraBufferCapacity = 1)

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = flow,
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = {},
                )
            }

            runOnIdle { flow.tryEmit(DestinationSheetUiEvent.ClearFocus) }
            waitForIdle()
            assertTrue(true)
        }

    // ---- Extra coverage test: verify toggling rules over time ----

    @Test
    fun `toggling search and keyboard flips fullscreen state across transitions`() =
        runComposeUiTest {
            val search = mutableStateOf("")
            val keyboard = mutableStateOf(false)
            val calls = mutableListOf<Boolean>()

            setContent {
                DestinationSheetUi(
                    searchFieldText = search.value,
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = keyboard.value,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = false,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = { search.value = it },
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = { calls += it },
                )
            }

            // Initial: empty + keyboard OFF -> favorites visible -> fullscreen=false
            waitForIdle()
            assertTrue(calls.isNotEmpty(), "Expected at least one fullscreen emission at start")
            assertEquals(false, calls.last(), "Expected fullscreen=false initially")

            // Make search non-empty -> fullscreen=true
            runOnIdle { search.value = "A" }
            waitForIdle()
            assertEquals(true, calls.last(), "Expected fullscreen=true when search becomes non-empty")

            // Back to empty, but keyboard ON -> fullscreen=true
            runOnIdle {
                search.value = ""
                keyboard.value = true
            }
            waitForIdle()
            assertEquals(true, calls.last(), "Expected fullscreen=true when keyboard is on (even with empty search)")

            // Keyboard OFF and empty -> fullscreen=false
            runOnIdle { keyboard.value = false }
            waitForIdle()
            assertEquals(false, calls.last(), "Expected fullscreen=false again when empty & keyboard off")
        }

    @Test
    fun `edit mode forces favorites visible resulting in onSheetFullscreenChange(false)`() =
        runComposeUiTest {
            var received: Boolean? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "not empty", // would normally make fullscreen=true
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    isFavoriteListInEditMode = true, // <- forces visible
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                    onFavoriteDeleteClick = {},
                    onFavoriteEditClick = {},
                    onFavoriteDiscardClick = { _ -> },
                    onFavoriteConfirmClick = {},
                    onFavoriteNameChange = { _, _ -> },
                    onReorderFavoriteList = { _, _ -> },
                    onSheetFullscreenChange = { received = it },
                )
            }

            waitForIdle()
            assertEquals(false, received)
        }
}
