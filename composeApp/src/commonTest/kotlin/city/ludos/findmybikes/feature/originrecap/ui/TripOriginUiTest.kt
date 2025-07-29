/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TripOriginUiTest {
    @Test
    fun `all tagged elements are present`() =
        runComposeUiTest {
            setContent {
                TripOriginRecapUi(
                    isProgressIndicatorVisible = false,
                    tripOriginName = "Main St.",
                    vehicleCount = 12,
                    vehicleCountColor = Color.Magenta,
                )
            }

            // Verify that each tagged element is in the hierarchy
            onNodeWithTag(ROW_TAG).assertIsDisplayed()
            onNodeWithTag(ICON_TAG).assertIsDisplayed()
            onNodeWithTag(INFO_TAG).assertIsDisplayed()
        }
}
