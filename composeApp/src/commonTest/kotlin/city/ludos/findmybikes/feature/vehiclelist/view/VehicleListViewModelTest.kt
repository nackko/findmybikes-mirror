/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import kotlin.test.Test
import kotlin.test.assertEquals

class VehicleListViewModelTest {
    @Test
    fun `uiState initial value matches default UiState`() {
        // Arrange
        val viewModel = VehicleListViewModel()

        // Act
        val uiState = viewModel.uiState.value

        // Assert
        val expected =
            VehicleListUiState(
                soon = "Vehicle list coming soon",
                dataSoon = "Data coming soon",
            )
        assertEquals(expected = expected, actual = uiState)
    }
}
