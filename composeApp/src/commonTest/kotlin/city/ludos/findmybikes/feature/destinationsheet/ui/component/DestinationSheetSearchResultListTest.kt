/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Created on Aug 16, 2025 by ChatGPT (updated for ListItem + add-to-favorite button)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.NoResult
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.Result
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DestinationSheetSearchResultListTest {
    @Test
    fun `renders list and item rows by tag`() =
        runComposeUiTest {
            val models: List<SearchResultUiModel> =
                listOf(
                    Result(id = "r-1", title = "Title A", subtitle = "Sub A", isAddToFavoriteButtonVisible = true),
                    Result(id = "r-2", title = "Title B", subtitle = "", isAddToFavoriteButtonVisible = false),
                    NoResult,
                )

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = models,
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
                )
            }

            // Root list visible
            onNodeWithTag(SEARCH_RESULT_LIST_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Each row is present (scroll into view to account for LazyColumn)
            listOf("r-1", "r-2", NoResult.id).forEach { id ->
                onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:$id", useUnmergedTree = true)
                    .performScrollTo()
                    .assertIsDisplayed()
            }
        }

    @Test
    fun `clicking a result item invokes onSearchResultClick with its id`() =
        runComposeUiTest {
            val clicked = mutableListOf<String>()
            val r1 = Result(id = "res-123", title = "Clickable item", subtitle = "Sub", isAddToFavoriteButtonVisible = true)

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(r1, NoResult),
                    onSearchResultClick = { clicked += it },
                    onAddSearchResultToFavoriteClick = {},
                )
            }

            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:${r1.id}", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()

            assertEquals(listOf("res-123"), clicked)
        }

    @Test
    fun `clicking NoResult row invokes onSearchResultClick with its id`() =
        runComposeUiTest {
            val clicked = mutableListOf<String>()

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(NoResult),
                    onSearchResultClick = { clicked += it },
                    onAddSearchResultToFavoriteClick = {},
                )
            }

            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:${NoResult.id}", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()

            assertEquals(listOf(NoResult.id), clicked)
        }

    @Test
    fun `add-to-favorite button is shown when flag true and calls onAddSearchResultToFavoriteClick`() =
        runComposeUiTest {
            val adds = mutableListOf<String>()
            val withAdd =
                Result(
                    id = "add-1",
                    title = "Addable",
                    subtitle = "s",
                    isAddToFavoriteButtonVisible = true,
                )

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(withAdd),
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = { adds += it },
                )
            }

            // Button exists under the item's subtree
            val buttonInRowMatcher =
                hasTestTag(DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG)
                    .and(hasAnyAncestor(hasTestTag("$SEARCH_RESULT_ITEM_TAG:${withAdd.id}")))

            onNode(buttonInRowMatcher, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()

            assertEquals(listOf("add-1"), adds)
        }

    @Test
    fun `add-to-favorite button is not composed when flag false`() =
        runComposeUiTest {
            val withoutAdd =
                Result(
                    id = "noadd-1",
                    title = "NoAdd",
                    subtitle = "",
                    isAddToFavoriteButtonVisible = false,
                )

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(withoutAdd),
                    onSearchResultClick = {},
                    onAddSearchResultToFavoriteClick = {},
                )
            }

            // Assert that within this row, no add button exists
            val buttonInRowMatcher =
                hasTestTag(DESTINATION_SEARCH_RESULT_ITEM_ADD_FAVORITE_BUTTON_TAG)
                    .and(hasAnyAncestor(hasTestTag("$SEARCH_RESULT_ITEM_TAG:${withoutAdd.id}")))

            onNodeWithTag("$SEARCH_RESULT_ITEM_TAG:${withoutAdd.id}", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()

            onNode(buttonInRowMatcher, useUnmergedTree = true)
                .assertDoesNotExist()
        }
}
