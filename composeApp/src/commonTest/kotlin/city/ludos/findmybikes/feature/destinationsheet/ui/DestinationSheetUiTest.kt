/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.feature.destinationsheet.ui.component.PROGRESS_INDICATOR_TAG
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SEARCH_RESULT_ITEM_TAG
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
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
                )
            }

            onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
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
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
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
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = { captured = it },
                    onSearchResultClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_TAG)
                .performTextInput("new query")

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
                    searchResultList = emptyList(),
                    onSearchFieldValueChange = {},
                    onSearchResultClick = {},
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
                    searchFieldText = "",
                    isSearchProgressIndicatorVisible = false,
                    searchResultList = results,
                    onSearchFieldValueChange = {},
                    onSearchResultClick = { clickedId = "2" },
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
}
