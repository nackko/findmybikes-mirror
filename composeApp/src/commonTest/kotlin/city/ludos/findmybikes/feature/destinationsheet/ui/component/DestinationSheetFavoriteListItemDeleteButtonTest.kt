/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 12, 2025 by nackko. (updated for shared edit control)
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemDeleteButtonTest {
    @Test
    fun `visible & enabled - renders button and icon, clickable`() =
        runComposeUiTest {
            var clicked = false

            setContent {
                DestinationSheetFavoriteListItemDeleteButton(
                    isVisible = true,
                    isEnable = true,
                    onClick = { clicked = true },
                )
            }

            // Uses shared control tags from the common composable
            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled()
                .assertHasClickAction()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_ICON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .performClick()

            assertTrue(clicked, "Expected onClick to be invoked when button is clicked")
        }

    @Test
    fun `not visible - control does not exist`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemDeleteButton(
                    isVisible = false,
                    isEnable = true,
                    onClick = {},
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
        }

    @Test
    fun `disabled - button is rendered but not enabled`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemDeleteButton(
                    isVisible = true,
                    isEnable = false,
                    onClick = {},
                )
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsNotEnabled()
        }

    @Test
    fun `visibility toggles with state (AnimatedVisibility)`() =
        runComposeUiTest {
            val visible = mutableStateOf(false)

            setContent {
                DestinationSheetFavoriteListItemDeleteButton(
                    isVisible = visible.value,
                    isEnable = true,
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

            // Hide again
            runOnIdle { visible.value = false }
            waitForIdle()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_EDIT_CONTROL_BUTTON_TAG, useUnmergedTree = true)
                .assertDoesNotExist()
        }
}
