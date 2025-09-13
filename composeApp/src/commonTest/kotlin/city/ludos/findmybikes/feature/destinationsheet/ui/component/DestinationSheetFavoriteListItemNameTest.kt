/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 12, 2025 by nackko. (updated for textAlpha animation)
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
                    textAlpha = 1f,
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
                    textAlpha = 1f,
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Home")

            runOnIdle { label.value = "Work" }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG).assertTextEquals("Work")
        }

    @Test
    fun `changing textAlpha keeps node present (animates via alpha)`() =
        runComposeUiTest {
            // We don't assert the numeric alpha (not exposed), but we exercise the animated path
            // and ensure the node stays composed/visible across alpha changes.
            val alpha = mutableStateOf(1f)

            // Optionally control the clock if you'd like to advance animations manually:
            // mainClock.autoAdvance = false

            setContent {
                DestinationSheetFavoriteListItemName(
                    text = "Home",
                    textAlign = TextAlign.Center,
                    textAlpha = alpha.value,
                )
            }

            // Node is there at start
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")

            // Drop alpha to 0f (fades out visually); node should still exist in the tree
            runOnIdle { alpha.value = 0f }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")

            // Raise alpha back to 1f; still present
            runOnIdle { alpha.value = 1f }
            waitForIdle()
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_NAME_TAG)
                .assertIsDisplayed()
                .assertTextEquals("Home")

            // If you wanted to step the clock to mid-animation:
            // mainClock.advanceTimeBy(120) // < 180ms total
            // mainClock.advanceTimeBy(1000) // finish animation
        }
}
