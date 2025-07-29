/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.usecase.GetOriginStationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

internal class MapViewModel(
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getOriginStationFlowUseCase: GetOriginStationFlowUseCase,
    private val getMarkerStylingUseCase: GetMarkerStylingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        observeTripOrigin()
    }

    fun onMapReady(isDarkTheme: Boolean) {
        getMobilityNetworkStatusFlowUseCase()
            .mapNotNull { result -> result.getOrNull()?.stationList }
            .map { stations ->
                stations.map { station ->
                    MarkerLocationAndStyle(
                        location = station.coordinates,
                        style =
                            getMarkerStylingUseCase(
                                isDarkTheme = isDarkTheme,
                                availabilityCount = station.availability.freeBikeCount,
                            ),
                    )
                }
            }.onEach { markers ->
                _uiState.update { it.copy(styledMarkerList = markers) }
            }.launchIn(viewModelScope)
    }

    private fun observeTripOrigin() {
        getOriginStationFlowUseCase()
            .onEach { tripOrigin ->
                _uiState.update { prev ->
                    prev.copy(
                        tripOriginCoordinates = tripOrigin?.coordinates,
                    )
                }
            }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class MapUiState(
    val styledMarkerList: List<MarkerLocationAndStyle> = emptyList(),
    val tripOriginCoordinates: Coordinates? = null,
)
