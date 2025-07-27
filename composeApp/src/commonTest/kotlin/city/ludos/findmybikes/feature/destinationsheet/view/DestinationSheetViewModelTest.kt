/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DestinationSheetViewModelTest {
    @Test
    fun `initial uiState has empty searchFieldText`() =
        runTest {
            val viewModel = DestinationSheetViewModel()
            // Initial state should have an empty searchFieldText
            assertEquals("", viewModel.uiState.value.searchFieldText)
        }

    @Test
    fun `onSearchFieldValueChange updates searchFieldText`() =
        runTest {
            val viewModel = DestinationSheetViewModel()
            viewModel.uiState.test {
                // Verify initial emission
                val initialState = awaitItem()
                assertEquals("", initialState.searchFieldText)

                // Perform the update
                viewModel.onSearchFieldValueChange("new search")
                // Verify new emission
                val updatedState = awaitItem()
                assertEquals("new search", updatedState.searchFieldText)

                cancelAndIgnoreRemainingEvents()
            }
        }
}
