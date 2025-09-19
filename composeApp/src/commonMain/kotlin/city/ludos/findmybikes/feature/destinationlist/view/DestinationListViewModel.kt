/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationlist.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.feature.originlist.view.filterOn
import city.ludos.findmybikes.feature.triprecap.ui.toDestinationStationUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.map

@OptIn(ExperimentalCoroutinesApi::class)
internal class DestinationListViewModel(
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val getTripDestinationStationUseCase: GetTripDestinationStationFlowUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = OriginListUiState())
    val uiState: StateFlow<OriginListUiState> = _uiState.asStateFlow()

    init {
        observeTripDestinationStation()
        viewModelScope.launch {
            observeBestTripList()
        }

        observeIsFavoriteDestination()
    }

    internal fun getRowStyling(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ) = getRowStylingUseCase(
        availabilityLevel = availabilityLevel,
        isSelected = isSelected,
        isDarkMode = isDarkMode,
        onSurface = onSurface,
        surface = surface,
        inverseOnSurface = inverseOnSurface,
    )

    internal fun onRowClick(stationId: String) =
        viewModelScope.launch {
            val station =
                getStationStatusByIdFlowUseCase(
                    stationId = stationId,
                ).filterNotNull()
                    .first()
            setTripDestinationStationUseCase(
                TripStep.DestinationStationStep(
                    id = stationId,
                    coordinates = station.coordinates,
                    name = station.name,
                ),
            )
        }

    internal fun onPullToRefresh() {
        _uiState.update { uiState ->
            uiState.copy(
                isRefreshing = true,
            )
        }
        viewModelScope.launch {
            refreshMobilityNetworkStatusUseCase(
                allowLocalData = false,
            )
            _uiState.update { prev ->
                prev.copy(
                    isRefreshing = false,
                )
            }
        }
    }

    private fun observeTripDestinationStation() {
        getTripDestinationStationUseCase()
            .onEach { originStation ->
                _uiState.update { prev ->
                    prev.copy(
                        selectedTripDestinationStationId = originStation?.id,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeIsFavoriteDestination() {
        combine(
            getTripDestinationUseCase().filterNotNull(),
            getCurrentMobilityNetworkDetailsFlowUseCase().filterNotNull(),
        ) { destination, details ->
            Pair(destination, details)
        }.flatMapLatest { (destination, details) ->
            isFavoriteDestinationFlowUseCase(
                mobilityNetworkId = details.id,
                destination = destination,
            )
        }.onEach { isFavorite ->
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    isTripDestinationFavorite = isFavorite,
                )
            }
        }.launchIn(viewModelScope)
    }

    private suspend fun observeBestTripList() {
        val destinationIsNotNull: Flow<Boolean> =
            getTripDestinationUseCase()
                .map { it != null }
                .distinctUntilChanged()

        get20BestTripListUseCaseFlow()
            .filterOn(destinationIsNotNull)
            .filter { tripList -> tripList.isNotEmpty() }
            .map { tripList ->
                tripList
                    .map { trip ->
                        trip.toDestinationStationUiModel(
                            emptySlotCount = { stationId ->
                                getEmptySlotCountForStation(
                                    stationId = stationId,
                                )
                            },
                        )
                    }.distinctBy { station -> station.id }
            }.onEach { stationUiModelList ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        mobilityNetworkStationList = stationUiModelList,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private suspend fun getEmptySlotCountForStation(stationId: String) =
        getStationStatusByIdFlowUseCase(stationId = stationId)
            .filterNotNull()
            .first()
            .availability.emptySlotCount
}

@KoverExclude
internal data class OriginListUiState(
    val isRefreshing: Boolean = false,
    val selectedTripDestinationStationId: String? = null,
    val selectedRowBackground: Color = Transparent,
    val mobilityNetworkStationList: List<ListItemUiModel> = emptyList(),
    val isTripDestinationFavorite: Boolean = false,
)
