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
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.CameraPadding.bottomMin
import city.ludos.findmybikes.core.design.layout.CameraPadding.endMin
import city.ludos.findmybikes.core.design.layout.CameraPadding.endTripRecap
import city.ludos.findmybikes.core.design.layout.CameraPadding.startMin
import city.ludos.findmybikes.core.design.layout.CameraPadding.topMapLibreLogo
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.feature.map.domain.entity.CameraPadding
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.entity.TripStepMarkerInfo
import city.ludos.findmybikes.feature.map.domain.usecase.GetMarkerStylingUseCase
import city.ludos.findmybikes.feature.map.view.MapUiEvent.FrameCoordinates
import city.ludos.findmybikes.feature.map.view.MapUiEvent.FrameUserAndCoordinates
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
internal class MapViewModel(
    private val getCurrentMobilityNetworkStationListFlowUseCase: GetCurrentMobilityNetworkStationListFlowUseCase,
    getTripDestinationFlowUseCase: GetTripDestinationFlowUseCase,
    private val getTripFlowUseCase: GetTripFlowUseCase,
    private val getMarkerStylingUseCase: GetMarkerStylingUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
    val getCurrentMobilityNetworkIdUseCase: GetCurrentMobilityNetworkIdUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<MapUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<MapUiEvent> = _uiEventChannel.receiveAsFlow()

    private val isMapReady = MutableStateFlow(false)

    private val tripDestinationFlow: StateFlow<TripStep.Destination?> =
        getTripDestinationFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )
    val isDestinationFavorite: Flow<Boolean> =
        combine(
            getCurrentMobilityNetworkIdUseCase(),
            getTripDestinationFlowUseCase(),
        ) { mobilityNetworkId, destination ->
            mobilityNetworkId to destination
        }.flatMapLatest { (mobilityNetworkId, destination) ->
            if (mobilityNetworkId.isNullOrBlank() || destination == null) {
                flowOf(false)
            } else {
                isFavoriteDestinationFlowUseCase(
                    mobilityNetworkId = mobilityNetworkId,
                    destination = destination,
                )
            }
        }.distinctUntilChanged()

    private var isInDarkTheme: Boolean? = null

    init {
        observeTabSelection()
        observeTrip()
        observeTripDestination()
        observeIsMapReady()
    }

    fun onMapReady(isDarkTheme: Boolean) {
        isInDarkTheme = isDarkTheme
        isMapReady.value = true
    }

    private fun observeTripDestination() {
        tripDestinationFlow
            .onEach { destination ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isTripRecapVisible = destination != null,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeTrip() =
        combine(
            getTripFlowUseCase(),
            getTabSelectionFlowUseCase(),
            isDestinationFavorite,
        ) { trip, tab, isFavorite ->
            updateTripStepMarkerList(
                trip = trip,
                isFavorite = isFavorite,
            )
            sendCameraFramingEvent(
                trip = trip,
                tabSelection = tab,
            )
        }.launchIn(viewModelScope)

    private fun observeIsMapReady() =
        isMapReady
            .flatMapLatest { isMapReady ->
                if (!isMapReady) {
                    emptyFlow()
                } else {
                    combine(
                        getTabSelectionFlowUseCase(),
                        getCurrentMobilityNetworkStationListFlowUseCase(),
                    ) { tabSelection, stationList -> tabSelection to stationList }
                }
            }.onEach { (tabSelection, stationList) ->
                _uiState.update { prev ->
                    prev.copy(circleMarkerInfoList = buildStationMarkerList(stationList = stationList, tabSelection = tabSelection))
                }
            }.launchIn(viewModelScope)

    private fun observeTabSelection() =
        combine(
            getTabSelectionFlowUseCase(),
            getCurrentMobilityNetworkStationListFlowUseCase(),
        ) { tab, stationList ->
            tab to stationList
        }.distinctUntilChangedBy { (tab, _) -> tab }
            .onEach { (tabSelection, stationList) ->

                _uiState.update { prev ->
                    prev.copy(
                        circleMarkerInfoList = buildStationMarkerList(stationList, tabSelection),
                    )
                }
            }.launchIn(viewModelScope)

    private fun updateTripStepMarkerList(
        trip: Trip,
        isFavorite: Boolean,
    ) = _uiState.update { prev ->
        prev.copy(
            tripStepMarkerInfoList =
                buildTripStepMarkerInfoList(
                    trip = trip,
                    isFavorite = isFavorite,
                ),
        )
    }

    private fun buildTripStepMarkerInfoList(
        trip: Trip,
        isFavorite: Boolean,
    ): List<TripStepMarkerInfo> =
        listOfNotNull(
            createFirstLegMarker(firstLeg = trip.firstLeg as? TripLeg.Defined),
        ) +
            createSecondLegMarker(
                secondLeg = trip.secondLeg,
                addFavoriteLayer = isFavorite && trip.thirdLeg is TripLeg.Undefined,
            ).orEmpty()
                .filterNotNull() +
            listOfNotNull(createThirdLegMarker(thirdLeg = trip.thirdLeg, isFavorite = isFavorite))

    private fun createFirstLegMarker(firstLeg: TripLeg.Defined?): TripStepMarkerInfo? =
        when (firstLeg?.arrival) {
            is TripStep.Destination ->
                TripStepMarkerInfo(
                    coordinates = firstLeg.arrival.coordinates,
                    iconResourcePath =
                        if (isInDarkTheme ?: true) {
                            Icons.Pin.Search.Path.INVERSE
                        } else {
                            Icons.Pin.Search.Path.DEFAULT
                        },
                    iconSize = TRIP_DESTINATION_ICON_SIZE,
                    iconScaleIOS = TRIP_DESTINATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                    // text = firstLeg.arrival.name, TODO: FMB-234 -- finish the job
                )
            is TripStep.OriginStationStep ->
                TripStepMarkerInfo(
                    coordinates = firstLeg.arrival.coordinates,
                    iconResourcePath =
                        if (isInDarkTheme ?: true) {
                            Icons.Pin.Origin.Path.INVERSE
                        } else {
                            Icons.Pin.Origin.Path.DEFAULT
                        },
                    iconSize = TRIP_STATION_ICON_SIZE,
                    iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                )
            is TripStep.DestinationStationStep,
            is TripStep.Origin, null,
            -> null
        }

    private fun createSecondLegMarker(
        secondLeg: TripLeg,
        addFavoriteLayer: Boolean,
    ): List<TripStepMarkerInfo?>? =
        when (secondLeg) {
            is TripLeg.Undefined -> null
            is TripLeg.Defined -> {
                when (secondLeg.arrival) {
                    is TripStep.DestinationStationStep ->
                        listOf(
                            if (addFavoriteLayer) {
                                TripStepMarkerInfo(
                                    coordinates = secondLeg.arrival.coordinates,
                                    iconResourcePath =
                                        if (isInDarkTheme
                                            ?: true
                                        ) {
                                            Icons.Pin.Favorite.Station.Path.INVERSE
                                        } else {
                                            Icons.Pin.Favorite.Station.Path.DEFAULT
                                        },
                                    iconSize = TRIP_STATION_ICON_SIZE * TRIP_STATION_FAVORITE_ICON_SIZE_FACTOR,
                                    iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS * TRIP_STATION_FAVORITE_ICON_IOS_SCALE_FACTOR,
                                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                                )
                            } else {
                                null
                            },
                            TripStepMarkerInfo(
                                coordinates = secondLeg.arrival.coordinates,
                                iconResourcePath =
                                    if (isInDarkTheme
                                        ?: true
                                    ) {
                                        Icons.Pin.Destination.Path.INVERSE
                                    } else {
                                        Icons.Pin.Destination.Path.DEFAULT
                                    },
                                iconSize = TRIP_STATION_ICON_SIZE,
                                iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                                iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                            ),
                        )
                    else ->
                        listOf(
                            TripStepMarkerInfo(
                                coordinates = secondLeg.arrival.coordinates,
                                iconResourcePath =
                                    if (isInDarkTheme
                                        ?: true
                                    ) {
                                        Icons.Pin.Destination.Path.INVERSE
                                    } else {
                                        Icons.Pin.Destination.Path.DEFAULT
                                    },
                                iconSize = TRIP_STATION_ICON_SIZE,
                                iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                                iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                            ),
                        )
                }
            }
        }

    private fun createThirdLegMarker(
        thirdLeg: TripLeg,
        isFavorite: Boolean,
    ): TripStepMarkerInfo? =
        when (thirdLeg) {
            is TripLeg.Undefined -> null
            is TripLeg.Defined -> {
                val destination = thirdLeg.arrival as TripStep.Destination

                TripStepMarkerInfo(
                    coordinates = destination.coordinates,
                    iconResourcePath =
                        when {
                            isFavorite -> {
                                if (isInDarkTheme ?: true) {
                                    Icons.Pin.Favorite.Path.INVERSE
                                } else {
                                    Icons.Pin.Favorite.Path.DEFAULT
                                }
                            }
                            else -> {
                                if (isInDarkTheme ?: true) {
                                    Icons.Pin.Search.Path.INVERSE
                                } else {
                                    Icons.Pin.Search.Path.DEFAULT
                                }
                            }
                        },
                    iconSize = TRIP_DESTINATION_ICON_SIZE,
                    iconScaleIOS = TRIP_DESTINATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                )
            }
        }

    private fun buildStationMarkerList(
        stationList: List<Station>,
        tabSelection: TabSelection,
    ): List<CircleMarkerInfo> =
        stationList.map { station ->
            CircleMarkerInfo(
                location = station.coordinates,
                style =
                    getMarkerStylingUseCase(
                        isDarkTheme = isInDarkTheme ?: true,
                        availabilityLevel =
                            if (tabSelection == ORIGIN) {
                                station.availability.freeBikeCount.toAvailabilityLevel()
                            } else {
                                station.availability.emptySlotCount.toAvailabilityLevel()
                            },
                    ),
            )
        }

    private suspend fun sendCameraFramingEvent(
        trip: Trip,
        tabSelection: TabSelection,
    ) {
        val firstLeg = trip.firstLeg as? TripLeg.Defined
        val secondLeg = trip.secondLeg as? TripLeg.Defined
        val thirdLeg = trip.thirdLeg as? TripLeg.Defined

        val padding = getCameraPadding()

        val event: MapUiEvent? =
            if (secondLeg == null) {
                // Rule 1: no second leg → frame user + firstLeg.arrival
                firstLeg?.let {
                    MapUiEvent.FrameUserAndCoordinates(
                        toFrame = it.arrival.coordinates,
                        cameraPadding = padding,
                    )
                }
            } else if (tabSelection == TabSelection.ORIGIN) {
                // Rule 2: origin tab → frame user + firstLeg.arrival
                firstLeg?.let {
                    MapUiEvent.FrameUserAndCoordinates(
                        toFrame = it.arrival.coordinates,
                        cameraPadding = padding,
                    )
                }
            } else {
                // Rule 3: destination tab
                if (thirdLeg != null) {
                    MapUiEvent.FrameCoordinates(
                        coordinateList =
                            listOf(
                                thirdLeg.depart.coordinates,
                                thirdLeg.arrival.coordinates,
                            ),
                        cameraPadding = padding,
                    )
                } else {
                    MapUiEvent.FrameCoordinates(
                        coordinateList = listOf(secondLeg.arrival.coordinates),
                        cameraPadding = padding,
                    )
                }
            }

        if (event != null) {
            _uiEventChannel.send(event)
        }
    }

    private fun getCameraPadding(): CameraPadding {
        val isTripActive = tripDestinationFlow.value != null

        val top = topMapLibreLogo
        val start = startMin

        val end =
            if (isTripActive) {
                endTripRecap
            } else {
                endMin
            }

        val bottom = bottomMin

        return CameraPadding(
            top = top,
            bottom = bottom,
            start = start,
            end = end,
        )
    }
}

@KoverExclude
internal data class MapUiState(
    val circleMarkerInfoList: List<CircleMarkerInfo> = emptyList(),
    val tripStepMarkerInfoList: List<TripStepMarkerInfo> = emptyList(),
    val isTripRecapVisible: Boolean = false,
)

@KoverExclude
internal sealed class MapUiEvent {
    @KoverExclude
    data class FrameUserAndCoordinates(
        val toFrame: Coordinates,
        val cameraPadding: CameraPadding,
    ) : MapUiEvent()

    @KoverExclude
    data class FrameCoordinates(
        val coordinateList: List<Coordinates>,
        val cameraPadding: CameraPadding,
    ) : MapUiEvent()
}

private const val TRIP_MARKER_ICON_OFFSET_Y = -15.0f
private const val TRIP_STATION_ICON_SIZE = 1.2f
private const val TRIP_STATION_ICON_SCALE_IOS = 0.45f // todo: FMB-174 -- use expect/actual
private const val TRIP_DESTINATION_ICON_SIZE = 0.9f
private const val TRIP_DESTINATION_ICON_SCALE_IOS = 0.3f // todo: FMB-174 -- use expect/actual
private const val TRIP_ORIGIN_STATION_ICON_PATH = "files/icon_pin_up_black.png"
private const val TRIP_DESTINATION_STATION_ICON_PATH = "files/icon_pin_down_black.png"
private const val TRIP_DESTINATION_ICON_PATH = "files/icon_pin_search_black.png"

private const val TRIP_DESTINATION_FAVORITE_PIN_ICON_PATH = "files/icon_pin_favorite_black.png"
private const val TRIP_STATION_FAVORITE_ICON_PATH = "files/icon_favorite_white.png"
private const val TRIP_STATION_FAVORITE_ICON_SIZE_FACTOR = 0.65f
private const val TRIP_STATION_FAVORITE_ICON_IOS_SCALE_FACTOR = 0.6f
