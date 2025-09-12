/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 12, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.style.TextAlign
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemNameTest {
    @Test
    fun `renders name text with default test tag`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemName(
                    text = "Home",
                    textAlign = TextAlign.Center,
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")
        }

    @Test
    fun `recomposition updates displayed text`() =
        runComposeUiTest {
            val label = mutableStateOf("Home")

            setContent {
                DestinationSheetFavoriteListItemName(
                    text = label.value,
                    textAlign = TextAlign.Left,
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Home")

            runOnIdle { label.value = "Work" }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Work")
        }
}
