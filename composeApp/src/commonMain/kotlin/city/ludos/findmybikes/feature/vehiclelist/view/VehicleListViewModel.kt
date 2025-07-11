/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.lifecycle.ViewModel
import city.ludos.findmybikes.core.annotation.KoverExclude
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VehicleListViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(value = VehicleListUiState())
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()
}

@KoverExclude
data class VehicleListUiState(
    val soon: String = "Vehicle list coming soon",
    val dataSoon: String = "Data coming soon",
)
