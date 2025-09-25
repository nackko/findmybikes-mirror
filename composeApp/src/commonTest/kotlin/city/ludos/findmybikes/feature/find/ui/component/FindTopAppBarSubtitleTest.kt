/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FindTopAppBarSubtitleTest {
    @Test
    fun `renders mobility network name`() =
        runComposeUiTest {
            setContent {
                FindMyBikesTheme {
                    FindTopAppBarSubtitle(mobilityNetworkName = "BiciMAD")
                }
            }

            onNodeWithTag(FIND_TOP_APP_BAR_SUBTITLE_TAG)
                .assertIsDisplayed()
                .assertTextEquals("BiciMAD")
        }
}
