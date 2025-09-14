/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemDiscardButtonTest {
    @Test
    fun `visible - renders shared control button and icon, clickable`() =
        runComposeUiTest {
            var clicked = false

            setContent {
                DestinationSheetFavoriteListItemDiscardButton(
                    isVisible = true,
                    isCountdownVisible = false,
                    countdownProgressPercents = 0.0f,
                    onClick = { clicked = true },
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled() // discard is always enabled when visible
                .assertHasClickAction()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_ICON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .performClick()

            assertTrue(clicked, "Expected onClick to be invoked when discard button is clicked")
        }

    @Test
    fun `not visible - control does not exist`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemDiscardButton(
                    isVisible = false,
                    isCountdownVisible = false,
                    countdownProgressPercents = 0.0f,
                    onClick = {},
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
        }

    @Test
    fun `visibility toggles with state (AnimatedVisibility)`() =
        runComposeUiTest {
            val visible = mutableStateOf(false)

            setContent {
                DestinationSheetFavoriteListItemDiscardButton(
                    isVisible = visible.value,
                    isCountdownVisible = false,
                    countdownProgressPercents = 0.0f,
                    onClick = {},
                )
            }

            // Initially hidden
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertDoesNotExist()

            // Show
            runOnIdle { visible.value = true }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled()

            // Hide again
            runOnIdle { visible.value = false }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
        }

    @Test
    fun `countdown visible - shows determinate progress with given value`() =
        runComposeUiTest {
            val progress = 0.7f

            setContent {
                DestinationSheetFavoriteListItemDiscardButton(
                    isVisible = true,
                    isCountdownVisible = true,
                    countdownProgressPercents = progress,
                    onClick = {},
                )
            }

            // Find any determinate progress indicator with our progress value
            onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(progress, 0f..1f)))
                .assertIsDisplayed()
        }
}
