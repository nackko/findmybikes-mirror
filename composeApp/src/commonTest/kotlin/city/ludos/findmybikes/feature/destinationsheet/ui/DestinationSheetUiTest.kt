/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 26, 2025 by nackko. (UI tests updated)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.feature.destinationsheet.ui.component.DESTINATION_SHEET_CONTENT_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FAVORITE_ITEM_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FAVORITE_LIST_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.PROGRESS_INDICATOR_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SEARCH_RESULT_ITEM_TAG
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DestinationSheetUiTest {
    @Test
    fun `initial state shows content and search field by tags`() =
        runComposeUiTest {
            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            onNodeWithTag(DESTINATION_SHEET_CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(SEARCH_FIELD_TAG).assertIsDisplayed()
        }

    @Test
    fun `display shows provided search text`() =
        runComposeUiTest {
            val initial = "Hello Compose"
            setContent {
                DestinationSheetUi(
                    searchFieldText = initial,
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).assertIsDisplayed()
            onNodeWithTag(SEARCH_FIELD_TAG).assertTextContains(initial)
        }

    @Test
    fun `text change invokes callback`() =
        runComposeUiTest {
            var captured = ""
            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = { captured = it },
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG).performClick()
            onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("new query")
            waitForIdle()

            assertEquals(
                "new query",
                captured,
                "Expected onSearchFieldValueChange to be called with the entered text",
            )
        }

    @Test
    fun `progress indicator is shown when loading`() =
        runComposeUiTest {
            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = true,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            onNodeWithTag(PROGRESS_INDICATOR_TAG).assertIsDisplayed()
        }

    @Test
    fun `search results list displays items and item click invokes callback`() =
        runComposeUiTest {
            val results =
                listOf(
                    SearchResultUiModel.Result(id = "1", title = "Place A", subtitle = ""),
                    SearchResultUiModel.Result(id = "2", title = "Place B", subtitle = ""),
                )
            var clickedId: String? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "pla",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = emptyList(),
                    searchResultList = results,
                    onSearchFieldValueChange = {},
                    onSearchResultClick = { clickedId = it },
                    onFavoriteClick = {},
                )
            }

            results.forEach { item ->
                onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:${item.id}")
                    .assertIsDisplayed()
                    .assertTextContains(item.title)
            }

            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:2").performClick()
            assertEquals("2", clickedId)
        }

    @Test
    fun `favorites are visible when search is empty and keyboard is off`() =
        runComposeUiTest {
            val favorites =
                listOf(
                    FavoriteUiModel(id = "fav-1", name = "Home"),
                    FavoriteUiModel(id = "fav-2", name = "Library"),
                )

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false, // keyboard hidden → list should show
                    uiEventFlow = emptyFlow(),
                    favoriteList = favorites,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            // List container is present
            onNodeWithTag(FAVORITE_LIST_TAG).assertIsDisplayed()

            // Each favorite item is present and clickable
            favorites.forEach { fav ->
                onNodeWithTag("$FAVORITE_ITEM_TAG:${fav.id}")
                    .assertIsDisplayed()
                    .assertTextContains(fav.name)
            }
        }

    @Test
    fun `favorite click invokes callback`() =
        runComposeUiTest {
            val favorites = listOf(FavoriteUiModel(id = "fav-42", name = "Work"))
            var clicked: String? = null

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = false,
                    uiEventFlow = emptyFlow(),
                    favoriteList = favorites,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = { clicked = it },
                )
            }

            onNodeWithTag("$FAVORITE_ITEM_TAG:fav-42").performClick()
            assertEquals("fav-42", clicked)
        }

    @Test
    fun `favorites are hidden when keyboard is on`() =
        runComposeUiTest {
            // Let exit animations settle before asserting visibility.
            mainClock.autoAdvance = false

            val favorites = listOf(FavoriteUiModel(id = "fav-1", name = "Home"))

            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = true, // keyboard shown → list should hide
                    uiEventFlow = emptyFlow(),
                    favoriteList = favorites,
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            mainClock.advanceTimeBy(1_000) // give time for the hide animation
            waitForIdle()

            // Node may remain in the tree during/after animation; assert it's not displayed.
            onNodeWithTag(FAVORITE_LIST_TAG).assertIsNotDisplayed()
        }

    @Test
    fun `favorites are hidden when search text is not empty, regardless of keyboard visibility`() =
        runComposeUiTest {
            mainClock.autoAdvance = false

            fun renderAndAssertHidden(isKeyboardOnScreen: Boolean) {
                setContent {
                    DestinationSheetUi(
                        searchFieldText = "p", // non-empty
                        isSearchProgressIndicatorVisible = false,
                        isKeyboardOnScreen = isKeyboardOnScreen,
                        uiEventFlow = emptyFlow(),
                        favoriteList = listOf(FavoriteUiModel(id = "fav-1", name = "Home")),
                        searchResultList = emptyList(),
                        onSearchFieldValueChange = {},
                        onSearchResultClick = {},
                        onFavoriteClick = {},
                    )
                }

                // Let any enter/exit animations settle so the node becomes not displayed.
                mainClock.advanceTimeBy(1_000)
                waitForIdle()

                // The favorites node may still exist in the tree during/after exit animation,
                // so we assert it's NOT DISPLAYED instead of NOT EXISTING.
                onNodeWithTag(FAVORITE_LIST_TAG).assertIsNotDisplayed()
            }

            renderAndAssertHidden(isKeyboardOnScreen = false)
            renderAndAssertHidden(isKeyboardOnScreen = true)
        }

    @Test
    fun `ClearFocus event clears focus from the search field`() =
        runComposeUiTest {
            val events = MutableSharedFlow<DestinationSheetUiEvent>(extraBufferCapacity = 1)

            setContent {
                DestinationSheetUi(
                    searchFieldText = "query",
                    isSearchProgressIndicatorVisible = false,
                    isKeyboardOnScreen = true,
                    uiEventFlow = events,
                    favoriteList = emptyList(),
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                    onFavoriteClick = {},
                )
            }

            // Focus the field, then emit ClearFocus and verify it loses focus
            onNodeWithTag(SEARCH_FIELD_TAG).performClick()
            onNodeWithTag(SEARCH_FIELD_TAG).assertIsFocused()

            events.tryEmit(DestinationSheetUiEvent.ClearFocus)
            waitForIdle()

            onNodeWithTag(SEARCH_FIELD_TAG).assertIsNotFocused()
        }
}
