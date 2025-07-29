/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetTripOriginStationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class FindViewModel(
    private val startUserLocationUpdateUseCase: StartLocationUpdateUseCase,
    private val getUserLocationFlowUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val loadNearestMobilityNetworkStatusUseCase: LoadNearestMobilityNetworkStatusUseCase,
    private val setTabSelectionUseCase: SetTabSelectionUseCase,
    private val getTabSelectionUseCase: GetTabSelectionFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = FindUiState())
    val uiState: StateFlow<FindUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<FindUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<FindUiEvent> = _uiEventChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            loadNearestMobilityNetworkStatusUseCase()
                .onFailure { exception ->
                    _uiState.update { previousState ->
                        previousState.copy(
                            isErrorMessageVisible = true,
                            errorMessage = exception.message,
                        )
                    }
                }.onSuccess {
                    tripOriginAutoSelect()
                }
        }
    }

    fun onLocationPermissionNotGranted() {
        viewModelScope.launch {
            _uiEventChannel.send(element = FindUiEvent.LaunchLocationPermissionRequest)
        }

        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = true,
            )
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = true,
            )
        }
    }

    fun onLocationPermissionGranted() {
        viewModelScope.launch {
            startUserLocationUpdateUseCase(intervalMillis = LOCATION_REQUEST_INTERVAL_MILLIS)

            getUserLocationFlowUseCase()
                .collect { result ->
                    result.fold(
                        onSuccess = { _ ->
                            _uiState.update { uiState ->
                                uiState.copy(
                                    isProgressIndicatorVisible = false,
                                    isErrorMessageVisible = false,
                                )
                            }
                        },
                        onFailure = { exception ->
                            handleLocationException(exception = exception)
                        },
                    )
                }
        }

        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = false,
            )
        }
    }

    fun onNaughtyButtonClick() = viewModelScope.launch { _uiEventChannel.send(element = OpenAppSettings) }

    fun onPageSelected(newPage: TabSelection) {
        setTabSelectionUseCase(newPage)

        viewModelScope.launch {
            if (newPage == ORIGIN) {
                _uiEventChannel.send(HideBottomSheet)
            } else {
                _uiEventChannel.send(ExpandBottomSheet)
            }
        }
    }

    private fun tripOriginAutoSelect() {
        combine(
            getMobilityNetworkStatusFlowUseCase(),
            getTripOriginStationFlowUseCase(),
            getUserLocationFlowUseCase(),
        ) { networkStatus, tripOrigin, userLocationResult ->
            Triple(networkStatus, tripOrigin, userLocationResult)
        }.takeWhile { (_, tripOrigin, _) -> tripOrigin == null }
            .mapNotNull { (networkStatus, _, userLocationResult) ->
                val stationList = networkStatus.getOrNull()?.stationList
                val userLocation = userLocationResult.getOrNull()

                if (stationList != null && userLocation != null && stationList.isNotEmpty()) {
                    stationList to userLocation
                } else {
                    null
                }
            }.map { (stationList, originUser) ->
                stationList
                    .filter { station -> station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL }
                    .minByOrNull { station -> station.coordinates.distanceTo(destination = originUser.coordinates).meters }
                    ?.let { tripOriginStation ->
                        setTripOriginStationUseCase(
                            TripStep.OriginStation(
                                id = tripOriginStation.id,
                                coordinates = tripOriginStation.coordinates,
                                name = tripOriginStation.name,
                                vehicleCount = tripOriginStation.availability.freeBikeCount,
                            ),
                        )
                    }
            }.launchIn(viewModelScope)
    }

    private fun handleLocationException(exception: Throwable) =
        when (exception) {
            is PermissionDenied ->
                viewModelScope.launch { _uiEventChannel.send(element = FindUiEvent.LaunchLocationPermissionRequest) }

            is PermissionDeniedForever ->
                viewModelScope.launch { _uiEventChannel.send(element = OpenAppSettings) }

            is NoTracking ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isErrorMessageVisible = true,
                        errorMessage = "Location tracking is OFF",
                    )
                }
            is Waiting ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isErrorMessageVisible = true,
                        errorMessage = "Location tracking is waiting on fix",
                    )
                }
            else ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isErrorMessageVisible = true,
                        errorMessage = "${exception.message}",
                    )
                }
        }
}

@KoverExclude
internal data class FindUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val isErrorMessageVisible: Boolean = false,
    val isNaughtyButtonVisible: Boolean = false,
    val errorMessage: String? = null,
)

@KoverExclude
internal sealed class FindUiEvent {
    object OpenAppSettings : FindUiEvent()

    object LaunchLocationPermissionRequest : FindUiEvent()

    object ExpandBottomSheet : FindUiEvent()

    object HideBottomSheet : FindUiEvent()
}

private const val LOCATION_REQUEST_INTERVAL_MILLIS = 3000L
