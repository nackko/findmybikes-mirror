/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VehicleListScreenTest {
    @Test
    fun `When screen is displayed then ui elements are displayed`() =
        runComposeUiTest {
            // prepare and act
            setContent {
                VehicleListScreen(
                    soon = "soon",
                    dataSoon = "dataSoon",
                )
            }

            // assert
            onNodeWithText("dataSoon")
                .assertIsDisplayed()
            onNodeWithText("soon")
                .assertIsDisplayed()
        }
}
