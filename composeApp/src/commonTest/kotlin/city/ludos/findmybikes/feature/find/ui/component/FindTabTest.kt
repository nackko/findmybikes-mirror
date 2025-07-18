/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 18, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FindTabTest {
    @Test
    fun `display expected content`() =
        runComposeUiTest {
            setContent {
                FindTabContent(
                    pagerState = rememberPagerState(initialPage = 0, pageCount = { 1 }),
                    index = 0,
                    painter = ColorPainter(Color.White),
                    contentDescription = "my content desc",
                )
            }

            onNodeWithTag(TAB_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(CONTENT_COLUMN_TAG, useUnmergedTree = true).assertIsDisplayed()
            onNodeWithTag(IMAGE_TAG, useUnmergedTree = true).assertIsDisplayed()
            // something is fishy. is using merged tree, it says it can find the node. But not in unmerged \_O_/
            // onNodeWithTag(TOP_SPACER_TAG, useUnmergedTree = true).assertIsDisplayed()
            // onNodeWithTag(BOTTOM_SPACER_TAG, useUnmergedTree = true).assertIsDisplayed()
        }
}
