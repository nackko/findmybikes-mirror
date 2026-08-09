/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SearchFieldClearButtonTest {
    @Test
    fun `visible button is displayed and click invokes callback`() =
        runComposeUiTest {
            var clicked = false

            setContent {
                SearchFieldClearButton(
                    isVisible = true,
                    onClick = { clicked = true },
                )
            }

            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_TAG).assertIsDisplayed()
            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_ICON_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_TAG).performClick()
            waitForIdle()
            assertTrue(clicked)
        }

    @Test
    fun `button is not composed when not visible`() =
        runComposeUiTest {
            setContent {
                SearchFieldClearButton(
                    isVisible = false,
                    onClick = {},
                )
            }

            onNodeWithTag(SEARCH_FIELD_CLEAR_BUTTON_TAG).assertDoesNotExist()
        }
}
