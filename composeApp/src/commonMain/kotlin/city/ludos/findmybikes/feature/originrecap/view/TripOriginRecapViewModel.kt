/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
internal class OriginRecapViewModel(
    getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    getTripOriginRecapStylingUseCase: GetTripOriginRecapStylingUseCase,
    getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = OriginRecapUiState())
    val uiState: StateFlow<OriginRecapUiState> = _uiState.asStateFlow()

    init {
        getTripOriginStationFlowUseCase()
            .filterNotNull()
            .flatMapLatest { tripOrigin ->
                getStationStatusByIdFlowUseCase(stationId = tripOrigin.id)
                    .filterNotNull()
                    .map { station ->
                        tripOrigin to station
                    }
            }.onEach { (tripOrigin, station) ->
                val vehicleCount = station.availability.freeBikeCount

                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        isProgressIndicatorVisible = false,
                        name = tripOrigin.name,
                        vehicleCount = vehicleCount,
                        vehicleCountColor =
                            getTripOriginRecapStylingUseCase(
                                availabilityLevel = vehicleCount.toAvailabilityLevel(),
                            ).availabilityColor,
                    )
                }
            }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class OriginRecapUiState(
    val isProgressIndicatorVisible: Boolean = true,
    val name: String = "",
    val vehicleCount: Int = 0,
    val vehicleCountColor: Color = Black,
)
