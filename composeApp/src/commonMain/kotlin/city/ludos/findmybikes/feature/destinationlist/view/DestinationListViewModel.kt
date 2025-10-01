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
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.core.list.view.ListUiEvent.ScrollRoulette
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.feature.originlist.view.filterOn
import city.ludos.findmybikes.feature.triprecap.ui.toDestinationStationUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.map

@OptIn(ExperimentalCoroutinesApi::class)
internal class DestinationListViewModel(
    val getCurrentMobilityNetworkIdUseCase: GetCurrentMobilityNetworkIdUseCase,
    private val getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    getTripDestinationStationUseCase: GetTripDestinationStationFlowUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
    private val getFavoriteByIdFlowUseCase: GetFavoriteByIdFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = OriginListUiState())
    val uiState: StateFlow<OriginListUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<ListUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<ListUiEvent> = _uiEventChannel.receiveAsFlow()

    private val isRouletteScrollReady = MutableStateFlow(false)
    private val autoScrollSignal = MutableStateFlow(true)

    private val tripDestinationStation: StateFlow<TripStep.DestinationStationStep?> =
        getTripDestinationStationUseCase()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(),
                initialValue = null,
            )

    val best20TripList: StateFlow<List<Trip>> =
        get20BestTripListUseCaseFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    init {
        observeTripOriginStation()
        observeTripDestinationStation()
        observeBestTripList()
        observeTripDestination()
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

    internal fun onRowHighlight(stationId: String) =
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

    internal fun onPullToRefresh() = refresh()

    private fun refresh() {
        viewModelScope.launch {
            refreshMobilityNetworkStatusUseCase(
                allowLocalData = false,
            )
            autoScrollSignal.value = true
            _uiState.update { prev ->
                prev.copy(
                    isRefreshing = false,
                )
            }
        }
    }

    private fun observeTripOriginStation() {
        getTripOriginStationFlowUseCase()
            .filterNotNull()
            .onEach { originStation ->
                val updatedModelList =
                    best20TripList.value
                        .map { trip ->
                            val firstLeg = (trip.firstLeg as TripLeg.Defined)
                            val secondLeg = (trip.secondLeg as TripLeg.Defined)
                            val firstLegArrival = firstLeg.arrival as TripStep.OriginStationStep
                            val secondLegDepart = secondLeg.depart as TripStep.OriginStationStep

                            trip.copy(
                                firstLeg =
                                    firstLeg.copy(
                                        arrival =
                                            firstLegArrival.copy(
                                                coordinates = originStation.coordinates,
                                                name = originStation.name,
                                                id = originStation.id,
                                            ),
                                    ),
                                secondLeg =
                                    secondLeg.copy(
                                        depart =
                                            secondLegDepart.copy(
                                                coordinates = originStation.coordinates,
                                                name = originStation.name,
                                                id = originStation.id,
                                            ),
                                    ),
                            )
                        }.map { trip ->
                            trip.toDestinationStationUiModel(
                                emptySlotCount = { stationId ->
                                    getEmptySlotCountForStation(
                                        stationId = stationId,
                                    )
                                },
                            )
                        }.distinctBy { station -> station.id }

                _uiState.update { prevState ->
                    prevState.copy(
                        mobilityNetworkStationList = updatedModelList,
                    )
                }
            }.launchIn(viewModelScope)
    }

    internal fun onRouletteScrollReady() {
        isRouletteScrollReady.value = true
    }

    private fun observeTripDestinationStation() {
        tripDestinationStation
            .onEach { destinationStation ->
                destinationStation?.let {
                    if (autoScrollSignal.value) {
                        isRouletteScrollReady.filter { isReady -> isReady }.first()
                        val tripUiList = best20TripList.value.toDestinationStationUiModelList()

                        val destinationIndex =
                            tripUiList
                                .indexOfFirst { model ->
                                    model.id == destinationStation.id
                                }
                        _uiEventChannel.send(ScrollRoulette(targetIndex = destinationIndex))

                        autoScrollSignal.value = false
                    }
                } ?: run { autoScrollSignal.value = true }

                _uiState.update { prev ->
                    prev.copy(
                        selectedTripDestinationStationId = destinationStation?.id,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeTripDestination() {
        combine(
            getCurrentMobilityNetworkIdUseCase()
                .filterNotNull(),
            getTripDestinationUseCase(),
        ) { mobilityNetworkId, destination ->
            mobilityNetworkId to destination
        }.flatMapLatest { (mobilityNetworkId, destination) ->
            if (destination == null) {
                flowOf(destination to null)
            } else {
                getFavoriteByIdFlowUseCase(
                    favoriteId = destination.generateFavoriteId(mobilityNetworkId = mobilityNetworkId),
                ).map { favorite ->
                    destination to favorite
                }
            }
        }.onEach { (destination, favorite) ->
            _uiState.update { currentState ->
                currentState.copy(
                    isTripDestinationFavorite = favorite != null,
                    nameHeaderText =
                        when {
                            favorite != null -> favorite.displayName
                            destination !is TripStep.Destination.DestinationStation -> destination?.name.orEmpty()
                            else -> ""
                        },
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun observeBestTripList() {
        val destinationIsNotNull: Flow<Boolean> =
            getTripDestinationUseCase()
                .map { it != null }
                .distinctUntilChanged()

        best20TripList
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

    private suspend fun List<Trip>.toDestinationStationUiModelList() =
        map { trip ->
            trip.toDestinationStationUiModel(
                emptySlotCount = { stationId ->
                    getEmptySlotCountForStation(
                        stationId = stationId,
                    )
                },
            )
        }.distinctBy { station -> station.id }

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
    val nameHeaderText: String = "",
    val highlightIndex: Int? = null,
)
