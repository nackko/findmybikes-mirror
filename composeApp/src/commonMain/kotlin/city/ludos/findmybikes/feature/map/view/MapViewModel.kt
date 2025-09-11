/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.CameraPaddingConstants.FAB_HORIZONTAL_PADDING
import city.ludos.findmybikes.CameraPaddingConstants.FAB_VERTICAL_PADDING
import city.ludos.findmybikes.CameraPaddingConstants.MIN_BOTTOM_PADDING
import city.ludos.findmybikes.CameraPaddingConstants.MIN_END_PADDING
import city.ludos.findmybikes.CameraPaddingConstants.MIN_START_PADDING
import city.ludos.findmybikes.CameraPaddingConstants.TOP
import city.ludos.findmybikes.CameraPaddingConstants.TRIP_RECAP_PADDING
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
internal class MapViewModel(
    private val getCurrentMobilityNetworkStationListFlowUseCase: GetCurrentMobilityNetworkStationListFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val getTripDestinationFlowUseCase: GetTripDestinationFlowUseCase,
    private val getTripFlowUseCase: GetTripFlowUseCase,
    private val getMarkerStylingUseCase: GetMarkerStylingUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<MapUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<MapUiEvent> = _uiEventChannel.receiveAsFlow()

    private val tripFlow: StateFlow<Trip?> =
        getTripFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )

    private val tripDestinationFlow: StateFlow<TripStep.Destination?> =
        getTripDestinationFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )

    private val tabSelection: StateFlow<TabSelection> =
        getTabSelectionFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = DESTINATION,
            )

    private var isInDarkTheme: Boolean? = null

    init {
        observeTripOriginStation()
        observeTripDestination()
        observeTabSelection()
        observeIsFavoriteDestination()

        viewModelScope.launch {
            getTripFlowUseCase()
                .first { trip ->
                    trip.firstLeg != TripLeg.Undefined
                }.let { trip ->
                    updateTripStepMarkersWithFavoriteStatus(trip)
                    sendCameraFramingEvent()
                }
        }
    }

    fun onMapReady(isDarkTheme: Boolean) {
        isInDarkTheme = isDarkTheme
        getCurrentMobilityNetworkStationListFlowUseCase()
            .mapNotNull { result -> result.getOrNull() }
            .map { stationList ->
                stationList.map { station ->
                    CircleMarkerInfo(
                        location = station.coordinates,
                        style =
                            getMarkerStylingUseCase(
                                isDarkTheme = isDarkTheme,
                                availabilityLevel =
                                    if (tabSelection.value == ORIGIN) {
                                        station.availability.freeBikeCount.toAvailabilityLevel()
                                    } else {
                                        station.availability.emptySlotCount.toAvailabilityLevel()
                                    },
                            ),
                    )
                }
            }.onEach { markers ->
                _uiState.update { it.copy(circleMarkerInfoList = markers) }
            }.launchIn(viewModelScope)
    }

    private fun observeTripOriginStation() {
        getTripOriginStationFlowUseCase()
            .filterNotNull()
            .onEach { _ ->
                sendCameraFramingEvent()
            }.launchIn(viewModelScope)
    }

    private fun observeTripDestination() {
        getTripDestinationFlowUseCase()
            .filterNotNull()
            .onEach { _ ->
                sendCameraFramingEvent()
            }.launchIn(viewModelScope)
    }

    private fun observeIsFavoriteDestination() {
        combine(
            tripFlow.filterNotNull(),
            getTripDestinationFlowUseCase().filterNotNull(),
            getCurrentMobilityNetworkDetailsFlowUseCase().filterNotNull(),
        ) { trip, destination, details ->
            Triple(trip, destination, details)
        }.flatMapLatest { (trip, destination, details) ->
            isFavoriteDestinationFlowUseCase(
                mobilityNetworkId = details.id,
                destination = destination,
            ).map { isFavorite ->
                Pair(trip, isFavorite)
            }
        }.onEach { (trip, isFavorite) ->
            updateTripStepMarkerList(trip, isFavorite)
            sendCameraFramingEvent()
        }.launchIn(viewModelScope)
    }

    private suspend fun getCurrentFavoriteStatus(trip: Trip): Boolean {
        val destination = extractDestinationFromTrip(trip) ?: return false
        val networkDetails = getCurrentMobilityNetworkDetailsFlowUseCase().value

        return isFavoriteDestinationFlowUseCase(
            mobilityNetworkId = networkDetails?.id.orEmpty(),
            destination = destination,
        ).first()
    }

    private fun extractDestinationFromTrip(trip: Trip): TripStep.Destination? =
        when (val thirdLeg = trip.thirdLeg) {
            is TripLeg.Defined -> thirdLeg.arrival as? TripStep.Destination
            TripLeg.Undefined -> {
                when (val firstLeg = trip.firstLeg) {
                    is TripLeg.Defined -> firstLeg.arrival as? TripStep.Destination
                    TripLeg.Undefined -> null
                }
            }
        }

    private fun updateTripStepMarkerList(
        trip: Trip,
        isFavorite: Boolean,
    ) = _uiState.update { prev ->
        prev.copy(
            tripStepMarkerInfoList = buildTripStepMarkerInfoList(trip = trip, isFavorite = isFavorite),
        )
    }

    private fun updateTripStepMarkersWithFavoriteStatus(trip: Trip) {
        viewModelScope.launch {
            val isFavorite = getCurrentFavoriteStatus(trip)
            updateTripStepMarkerList(trip, isFavorite)
        }
    }

    private fun buildTripStepMarkerInfoList(
        trip: Trip,
        isFavorite: Boolean,
    ): List<TripStepMarkerInfo> =
        listOfNotNull(
            createFirstLegMarker(firstLeg = trip.firstLeg as TripLeg.Defined),
        ) +
            createSecondLegMarker(secondLeg = trip.secondLeg, addFavoriteLayer = isFavorite && trip.thirdLeg is TripLeg.Undefined)
                .orEmpty()
                .filterNotNull() +
            listOfNotNull(createThirdLegMarker(thirdLeg = trip.thirdLeg, isFavorite = isFavorite))

    private fun createFirstLegMarker(firstLeg: TripLeg.Defined): TripStepMarkerInfo? =
        when (firstLeg.arrival) {
            is TripStep.Destination ->
                TripStepMarkerInfo(
                    coordinates = firstLeg.arrival.coordinates,
                    iconResourcePath = TRIP_DESTINATION_ICON_PATH,
                    iconSize = TRIP_DESTINATION_ICON_SIZE,
                    iconScaleIOS = TRIP_DESTINATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                    text = firstLeg.arrival.name,
                )
            is TripStep.OriginStationStep ->
                TripStepMarkerInfo(
                    coordinates = firstLeg.arrival.coordinates,
                    iconResourcePath = TRIP_ORIGIN_STATION_ICON_PATH,
                    iconSize = TRIP_STATION_ICON_SIZE,
                    iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                )
            is TripStep.DestinationStationStep,
            is TripStep.Origin,
            -> null
        }

    private fun createSecondLegMarker(
        secondLeg: TripLeg,
        addFavoriteLayer: Boolean,
    ): List<TripStepMarkerInfo?>? =
        when (secondLeg) {
            is TripLeg.Defined -> {
                when (secondLeg.arrival) {
                    is TripStep.DestinationStationStep ->
                        listOf(
                            if (addFavoriteLayer) {
                                TripStepMarkerInfo(
                                    coordinates = secondLeg.arrival.coordinates,
                                    iconResourcePath = TRIP_STATION_FAVORITE_ICON_PATH,
                                    iconSize = TRIP_STATION_ICON_SIZE * TRIP_STATION_FAVORITE_ICON_SIZE_FACTOR,
                                    iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS * TRIP_STATION_FAVORITE_ICON_IOS_SCALE_FACTOR,
                                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                                )
                            } else {
                                null
                            },
                            TripStepMarkerInfo(
                                coordinates = secondLeg.arrival.coordinates,
                                iconResourcePath = TRIP_DESTINATION_STATION_ICON_PATH,
                                iconSize = TRIP_STATION_ICON_SIZE,
                                iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                                iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                            ),
                        )
                    else ->
                        listOf(
                            TripStepMarkerInfo(
                                coordinates = secondLeg.arrival.coordinates,
                                iconResourcePath = TRIP_DESTINATION_STATION_ICON_PATH,
                                iconSize = TRIP_STATION_ICON_SIZE,
                                iconScaleIOS = TRIP_STATION_ICON_SCALE_IOS,
                                iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                            ),
                        )
                }
            }
            TripLeg.Undefined -> null
        }

    private fun createThirdLegMarker(
        thirdLeg: TripLeg,
        isFavorite: Boolean,
    ): TripStepMarkerInfo? =
        when (thirdLeg) {
            is TripLeg.Defined -> {
                val destination = thirdLeg.arrival as TripStep.Destination

                TripStepMarkerInfo(
                    coordinates = destination.coordinates,
                    iconResourcePath = if (isFavorite) TRIP_DESTINATION_FAVORITE_PIN_ICON_PATH else TRIP_DESTINATION_ICON_PATH,
                    iconSize = TRIP_DESTINATION_ICON_SIZE,
                    iconScaleIOS = TRIP_DESTINATION_ICON_SCALE_IOS,
                    iconOffsetY = TRIP_MARKER_ICON_OFFSET_Y,
                    text = destination.name,
                )
            }
            TripLeg.Undefined -> null
        }

    private fun observeTabSelection() {
        getTabSelectionFlowUseCase()
            .onEach { tabSelection ->
                sendCameraFramingEvent()

                getCurrentMobilityNetworkStationListFlowUseCase().value.getOrNull()?.let { stationList ->
                    _uiState.update { prev ->
                        prev.copy(
                            circleMarkerInfoList =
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
                                },
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    private suspend fun sendCameraFramingEvent() {
        tripFlow.value?.let { trip ->
            if (tabSelection.value == ORIGIN) {
                val firstLeg = trip.firstLeg
                when (firstLeg) {
                    is TripLeg.Defined -> {
                        _uiEventChannel.send(
                            FrameUserAndCoordinates(
                                toFrame = firstLeg.arrival.coordinates,
                                cameraPadding = getCameraPadding(),
                            ),
                        )
                    }
                    TripLeg.Undefined -> { /* no op */ }
                }
            } else {
                val tripLeg = trip.thirdLeg
                when (tripLeg) {
                    is TripLeg.Defined -> {
                        _uiEventChannel.send(
                            FrameCoordinates(
                                coordinateList =
                                    listOf(
                                        tripLeg.depart.coordinates,
                                        tripLeg.arrival.coordinates,
                                    ),
                                cameraPadding = getCameraPadding(),
                            ),
                        )
                    }
                    TripLeg.Undefined -> {
                        val secondLeg = trip.secondLeg as? TripLeg.Defined
                        if (secondLeg != null) {
                            _uiEventChannel.send(
                                FrameCoordinates(
                                    coordinateList =
                                        listOf(
                                            secondLeg.arrival.coordinates,
                                        ),
                                    cameraPadding = getCameraPadding(),
                                ),
                            )
                        } else {
                            (trip.firstLeg as? TripLeg.Defined)?.let { firstLeg ->
                                _uiEventChannel.send(
                                    FrameUserAndCoordinates(
                                        toFrame = firstLeg.arrival.coordinates,
                                        cameraPadding = getCameraPadding(),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getCameraPadding(): CameraPadding {
        val isTripActive = tripDestinationFlow.value != null
        val isOriginTabSelected = tabSelection.value == ORIGIN

        val top = TOP
        val start = if (isTripActive) TRIP_RECAP_PADDING else MIN_START_PADDING

        val end =
            when {
                isOriginTabSelected -> MIN_END_PADDING
                isTripActive -> FAB_HORIZONTAL_PADDING
                else -> MIN_END_PADDING
            }

        val bottom =
            when {
                isOriginTabSelected -> MIN_BOTTOM_PADDING
                isTripActive -> FAB_VERTICAL_PADDING
                else -> MIN_BOTTOM_PADDING
            }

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
private const val TRIP_ORIGIN_STATION_ICON_PATH = "files/icon_pin_a_black.png"
private const val TRIP_DESTINATION_STATION_ICON_PATH = "files/icon_pin_b_black.png"
private const val TRIP_DESTINATION_ICON_PATH = "files/icon_pin_search_black.png"

private const val TRIP_DESTINATION_FAVORITE_PIN_ICON_PATH = "files/icon_pin_favorite_black.png"
private const val TRIP_STATION_FAVORITE_ICON_PATH = "files/icon_favorite.png"
private const val TRIP_STATION_FAVORITE_ICON_SIZE_FACTOR = 0.65f
private const val TRIP_STATION_FAVORITE_ICON_IOS_SCALE_FACTOR = 0.6f
