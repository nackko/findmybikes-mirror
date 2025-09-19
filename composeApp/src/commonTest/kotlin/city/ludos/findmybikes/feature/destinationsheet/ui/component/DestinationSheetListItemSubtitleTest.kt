/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DestinationSheetListItemSubtitleTest {
    @Test
    fun `initial state shows content`() =
        runComposeUiTest {
            setContent {
                DestinationSheetListItemSubtitle(
                    text = "test",
                )
            }

            onNodeWithTag(SEARCH_RESULT_SUBTITLE_TAG).assertIsDisplayed()
        }
}
