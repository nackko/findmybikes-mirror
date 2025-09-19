/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Created on Aug 16, 2025 by ChatGPT (tag-only + lazy-aware tests; unmerged tree aware).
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
    fun `renders list and results with and without subtitle and shows NoResult row`() =
        runComposeUiTest {
            val withSubtitle =
                Result(
                    id = "r-1",
                    title = "Title with subtitle",
                    subtitle = "Sub A",
                )
            val withoutSubtitle =
                Result(
                    id = "r-2",
                    title = "Title without subtitle",
                    subtitle = "",
                )

            val models: List<SearchResultUiModel> = listOf(withSubtitle, withoutSubtitle, NoResult)

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = models,
                    onSearchResultClick = {},
                )
            }

            // Root list visible
            onNodeWithTag(SEARCH_RESULT_LIST_TAG, useUnmergedTree = true).assertIsDisplayed()

            // Finders inside a specific row (query in UNMERGED tree)
            fun titleInRow(rowId: String) =
                onNode(
                    hasTestTag(SEARCH_RESULT_TITLE_TAG)
                        .and(hasAnyAncestor(hasTestTag("$SEARCH_RESULT_ITEM_TAG:$rowId"))),
                    useUnmergedTree = true,
                )

            fun subtitleInRow(rowId: String) =
                onNode(
                    hasTestTag(SEARCH_RESULT_SUBTITLE_TAG)
                        .and(hasAnyAncestor(hasTestTag("$SEARCH_RESULT_ITEM_TAG:$rowId"))),
                    useUnmergedTree = true,
                )

            // Row: with subtitle
            val row1Tag = "$SEARCH_RESULT_ITEM_TAG:${withSubtitle.id}"
            onNodeWithTag(row1Tag, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
            titleInRow(withSubtitle.id).assertIsDisplayed()
            subtitleInRow(withSubtitle.id).assertIsDisplayed() // should exist

            // Row: without subtitle
            val row2Tag = "$SEARCH_RESULT_ITEM_TAG:${withoutSubtitle.id}"
            onNodeWithTag(row2Tag, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
            titleInRow(withoutSubtitle.id).assertIsDisplayed()
            // No subtitle expected in this row (subtitle composable not emitted)

            // Row: NoResult (title exists; no subtitle)
            val noResTag = "$SEARCH_RESULT_ITEM_TAG:${NoResult.id}"
            onNodeWithTag(noResTag, useUnmergedTree = true).performScrollTo().assertIsDisplayed()
            titleInRow(NoResult.id).assertIsDisplayed()
        }

    @Test
    fun `clicking a result item invokes callback with its id`() =
        runComposeUiTest {
            val clicked = mutableListOf<String>()
            val r1 =
                Result(
                    id = "res-123",
                    title = "Clickable item",
                    subtitle = "Sub",
                )

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(r1, NoResult),
                    onSearchResultClick = { clicked += it },
                )
            }

            val rowTag = "$SEARCH_RESULT_ITEM_TAG:${r1.id}"
            onNodeWithTag(rowTag, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()

            assertEquals(listOf("res-123"), clicked)
        }

    @Test
    fun `NoResult row is clickable and calls callback with its id`() =
        runComposeUiTest {
            val clicked = mutableListOf<String>()

            setContent {
                DestinationSheetSearchResultList(
                    searchResultList = listOf(NoResult),
                    onSearchResultClick = { clicked += it },
                )
            }

            val rowTag = "$SEARCH_RESULT_ITEM_TAG:${NoResult.id}"
            onNodeWithTag(rowTag, useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
                .performClick()

            assertEquals(listOf(NoResult.id), clicked)
        }
}
