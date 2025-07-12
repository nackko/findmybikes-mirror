/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class VehicleListScreenTest {
    @Test
    fun `loading state shows only progress indicator`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = true,
                    isErrorMessageVisible = false,
                    errorMessage = null,
                    mobilityNetworkStatusRawString = "",
                )
            }

            onNodeWithTag(PROGRESS_TAG).assertIsDisplayed()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
        }

    @Test
    fun `error state shows only error message`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = true,
                    errorMessage = "Oops, something went wrong",
                    mobilityNetworkStatusRawString = "",
                )
            }

            onNodeWithTag(ERROR_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(CONTENT_TAG).assertDoesNotExist()
        }

    @Test
    fun `content state shows only the raw string`() =
        runComposeUiTest {
            setContent {
                VehicleListScreen(
                    isProgressIndicatorVisible = false,
                    isErrorMessageVisible = false,
                    errorMessage = null,
                    mobilityNetworkStatusRawString = "Network OK",
                )
            }

            onNodeWithTag(CONTENT_TAG).assertIsDisplayed()
            onNodeWithTag(PROGRESS_TAG).assertDoesNotExist()
            onNodeWithTag(ERROR_TAG).assertDoesNotExist()
        }
}
