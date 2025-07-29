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
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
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
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val getTripDestinationFlowUseCase: GetTripDestinationFlowUseCase,
    private val getMarkerStylingUseCase: GetMarkerStylingUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var isInDarkTheme: Boolean? = null

    init {
        observeOriginStation()
        observeDestination()
        observeTabSelection()
    }

    fun onMapReady(isDarkTheme: Boolean) {
        isInDarkTheme = isDarkTheme
        getMobilityNetworkStatusFlowUseCase()
            .mapNotNull { result -> result.getOrNull()?.stationList }
            .map { stationList ->
                stationList.map { station ->
                    MarkerLocationAndStyle(
                        location = station.coordinates,
                        style =
                            getMarkerStylingUseCase(
                                isDarkTheme = isDarkTheme,
                                availabilityLevel =
                                    if (getTabSelectionFlowUseCase().value == TabSelection.ORIGIN) {
                                        station.availability.freeBikeCount.toAvailabilityLevel()
                                    } else {
                                        station.availability.emptySlotCount.toAvailabilityLevel()
                                    },
                            ),
                    )
                }
            }.onEach { markers ->
                _uiState.update { it.copy(styledMarkerList = markers) }
            }.launchIn(viewModelScope)
    }

    private fun observeOriginStation() {
        getTripOriginStationFlowUseCase()
            .onEach { originStation ->
                _uiState.update { prev ->
                    prev.copy(
                        tripOriginStation = originStation, // ?.coordinates,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeDestination() {
        getTripDestinationFlowUseCase()
            .onEach { destination ->
                _uiState.update { prev ->
                    prev.copy(
                        tripDestination = destination,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeTabSelection() {
        getTabSelectionFlowUseCase()
            .onEach { tabSelection ->
                getMobilityNetworkStatusFlowUseCase().value.getOrNull()?.stationList?.let { stationList ->
                    _uiState.update { prev ->
                        prev.copy(
                            styledMarkerList =
                                stationList.map { station ->
                                    MarkerLocationAndStyle(
                                        location = station.coordinates,
                                        style =
                                            getMarkerStylingUseCase(
                                                isDarkTheme = isInDarkTheme ?: true,
                                                availabilityLevel =
                                                    if (tabSelection == TabSelection.ORIGIN) {
                                                        station.availability.freeBikeCount.toAvailabilityLevel()
                                                    } else {
                                                        station.availability.emptySlotCount.toAvailabilityLevel()
                                                    },
                                            ),
                                    )
                                },
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class MapUiState(
    val styledMarkerList: List<MarkerLocationAndStyle> = emptyList(),
    // val tripOriginStation: Coordinates? = null,
    val tripOriginStation: TripStep.OriginStation? = null,
    val tripDestination: TripStep.Destination? = null,
)
