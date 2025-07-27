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
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DestinationSheetUiTest {
    @Test
    fun `initial state shows title and search field by tags`() =
        runComposeUiTest {
            setContent {
                DestinationSheetUi(
                    searchFieldText = "",
                    onSearchFieldValueChange = {},
                )
            }

            // Content is shown via its test tag
            onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
            // Search field is present and editable
            onNodeWithTag(SEARCH_FIELD_TAG).assertIsDisplayed()
        }

    @Test
    fun `display shows provided search text`() =
        runComposeUiTest {
            val initial = "Hello Compose"
            setContent {
                DestinationSheetUi(
                    searchFieldText = initial,
                    onSearchFieldValueChange = {},
                )
            }

            // The passed-in text appears in the field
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
                    onSearchFieldValueChange = { captured = it },
                )
            }

            // Type into the field by tag
            onNodeWithTag(SEARCH_FIELD_TAG)
                .performTextInput("new query")

            waitForIdle()
            assertEquals("new query", captured, "Expected onSearchFieldValueChange to be called with the entered text")
        }
}
