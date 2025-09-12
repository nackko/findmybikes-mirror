/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 12, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DestinationSheetFavoriteListItemDeleteButtonTest {
    @Test
    fun `renders edit button and icon`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemDeleteButton()
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .assertIsEnabled()
                .assertHasClickAction()

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DELETE_ICON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
        }

    @Test
    fun `clicking edit button does not crash`() =
        runComposeUiTest {
            setContent {
                DestinationSheetFavoriteListItemDeleteButton()
            }

            onNodeWithTag(DESTINATION_FAVORITE_ITEM_DELETE_BUTTON_TAG, useUnmergedTree = true)
                .assertIsDisplayed()
                .performClick() // no-op; just ensure no crash
        }
}
