/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteByIdFlowUseCase
import city.ludos.findmybikes.core.list.ui.ListItemUiModel
import city.ludos.findmybikes.core.list.ui.toOriginStationUiModel
import city.ludos.findmybikes.core.list.view.ListUiEvent
import city.ludos.findmybikes.core.list.view.ListUiEvent.ScrollRoulette
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.Get20BestTripListUseCaseFlow
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.FAVORITE
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.SEARCH
import city.ludos.findmybikes.feature.originlist.view.ListHeaderIcon.WALK
import city.ludos.findmybikes.feature.triprecap.ui.toOriginStationUiModel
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
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

@OptIn(ExperimentalCoroutinesApi::class)
internal class OriginListViewModel(
    val getCurrentMobilityNetworkIdUseCase: GetCurrentMobilityNetworkIdUseCase,
    private val getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
    private val getCurrentMobilityNetworkStationListFlowUseCase: GetCurrentMobilityNetworkStationListFlowUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
    getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    getTripDestinationStationFlowUseCase: GetTripDestinationStationFlowUseCase,
    private val getUserOriginFlowUseCase: GetUserOriginFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
    private val getFavoriteByIdFlowUseCase: GetFavoriteByIdFlowUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
    private val isNetworkRequestInFlightUseCase: IsNetworkRequestInFlightUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = OriginListUiState())
    val uiState: StateFlow<OriginListUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<ListUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<ListUiEvent> = _uiEventChannel.receiveAsFlow()

    private val isRouletteScrollReady = MutableStateFlow(false)

    private val autoScrollSignal = MutableStateFlow(true)

    private val tripOriginStation: StateFlow<TripStep.OriginStationStep?> =
        getTripOriginStationFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(),
                initialValue = null,
            )

    val best20TripList: StateFlow<List<Trip>> =
        combine(
            get20BestTripListUseCaseFlow(),
            getTripDestinationStationFlowUseCase(),
        ) { tripList, destinationStation ->
            if (tripList.isEmpty() || destinationStation == null) {
                tripList
            } else {
                tripList
                    .map { trip ->
                        val secondLeg = trip.secondLeg as TripLeg.Defined
                        val thirdLeg = trip.thirdLeg as? TripLeg.Defined

                        trip.copy(
                            secondLeg =
                                secondLeg.copy(
                                    arrival =
                                        TripStep.DestinationStationStep(
                                            coordinates = destinationStation.coordinates,
                                            id = destinationStation.id,
                                            name = destinationStation.name,
                                        ),
                                ),
                            thirdLeg =
                                thirdLeg?.copy(
                                    depart =
                                        TripStep.DestinationStationStep(
                                            coordinates = destinationStation.coordinates,
                                            id = destinationStation.id,
                                            name = destinationStation.name,
                                        ),
                                ) ?: TripLeg.Undefined,
                        )
                    }.sortedBy { trip -> trip.totalDuration }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    init {
        combineStationListWithUserCoordinates()
        observeTripOriginStation()
        observeBestTripList()
        observeTripDestination()
        observeTabSelection()
        observeNetworkActivity()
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

            setTripOriginStationUseCase(
                originStationStep =
                    TripStep.OriginStationStep(
                        id = stationId,
                        coordinates = station.coordinates,
                        name = station.name,
                    ),
            )
            autoScrollSignal.value = false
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

    private fun observeTabSelection() =
        getTabSelectionFlowUseCase()
            .onEach { selection ->
                if (autoScrollSignal.value && selection == TabSelection.ORIGIN) {
                    isRouletteScrollReady.filter { isReady -> isReady }.first()

                    val tripUiList =
                        _uiState.filter { list -> list.mobilityNetworkStationList.isNotEmpty() }.first().mobilityNetworkStationList

                    val destinationIndex =
                        tripUiList
                            .indexOfFirst { model ->
                                model.id == _uiState.value.selectedTripOriginId
                            }
                    _uiEventChannel.send(ScrollRoulette(targetIndex = destinationIndex))

                    autoScrollSignal.value = false
                }
            }.launchIn(viewModelScope)

    private fun observeTripOriginStation() {
        tripOriginStation
            .onEach { originStation ->
                if (originStation == null) {
                    autoScrollSignal.value = true
                } else if (autoScrollSignal.value) {
                    isRouletteScrollReady.filter { isReady -> isReady }.first()

                    val tripUiList =
                        _uiState.filter { list -> list.mobilityNetworkStationList.isNotEmpty() }.first().mobilityNetworkStationList

                    val destinationIndex =
                        tripUiList
                            .indexOfFirst { model ->
                                model.id == originStation.id
                            }
                    _uiEventChannel.send(ScrollRoulette(targetIndex = destinationIndex))

                    autoScrollSignal.value = false
                }

                _uiState.update { prev ->
                    prev.copy(
                        selectedTripOriginId = originStation?.id,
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
                    listHeaderIcon =
                        when {
                            destination == null -> WALK
                            favorite != null -> FAVORITE
                            else -> SEARCH
                        },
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

    internal fun onRouletteScrollReady() {
        isRouletteScrollReady.value = true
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
                        trip.toOriginStationUiModel(
                            vehicleCount = { stationId ->
                                getVehicleCountForStation(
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

    private fun observeNetworkActivity() {
        isNetworkRequestInFlightUseCase()
            .onEach { isInFlight ->
                if (isInFlight) {
                    autoScrollSignal.value = true
                }
            }.launchIn(viewModelScope)
    }

    private suspend fun getVehicleCountForStation(stationId: String) =
        getStationStatusByIdFlowUseCase(stationId = stationId)
            .filterNotNull()
            .first()
            .availability.freeBikeCount

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun combineStationListWithUserCoordinates() {
        val destinationIsNull: Flow<Boolean> =
            getTripDestinationUseCase()
                .map { it == null }
                .distinctUntilChanged()

        val locationFlow =
            getUserOriginFlowUseCase()
                .mapNotNull { it.getOrNull() }
                .filterOn(destinationIsNull)

        getCurrentMobilityNetworkStationListFlowUseCase()
            .filterOn(destinationIsNull)
            .combine(locationFlow) { stationList, userOrigin ->
                stationList
                    .sortedBy { it.coordinates.distanceTo(destination = userOrigin.coordinates).meters }
                    .map { station -> station.toOriginStationUiModel(origin = userOrigin) }
            }.onEach { list ->
                _uiState.update { prev ->
                    prev.copy(
                        isRefreshing = false,
                        mobilityNetworkStationList = list,
                    )
                }
            }.launchIn(viewModelScope)
    }
}

fun <T, C> Flow<T>.filterOn(
    control: Flow<C>,
    predicate: suspend (C) -> Boolean,
): Flow<T> =
    this
        .combine(control) { t, c -> t to c }
        .filter { (_, c) -> predicate(c) }
        .map { (t, _) -> t }

/** Shortcut when the control flow is a Boolean gate. */
fun <T> Flow<T>.filterOn(control: Flow<Boolean>): Flow<T> = filterOn(control) { it }

enum class ListHeaderIcon {
    WALK,
    SEARCH,
    FAVORITE,
}

@KoverExclude
internal data class OriginListUiState(
    val isRefreshing: Boolean = false,
    val selectedTripOriginId: String? = null,
    val selectedRowBackground: Color = Transparent,
    val mobilityNetworkStationList: List<ListItemUiModel> = emptyList(),
    val listHeaderIcon: ListHeaderIcon = WALK,
    val nameHeaderText: String = "",
)
