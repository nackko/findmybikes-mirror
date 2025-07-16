/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.common.LocationUpdateException
import city.ludos.findmybikes.core.common.entity.Coordinates
import city.ludos.findmybikes.core.common.geomath.distanceTo
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.vehiclelist.ui.StationUiModel
import city.ludos.findmybikes.feature.vehiclelist.ui.toUiModel
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiEvent.LaunchLocationPermissionRequest
import city.ludos.findmybikes.feature.vehiclelist.view.VehicleListUiEvent.OpenAppSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.ranges.contains
import kotlin.time.Duration

internal class VehicleListViewModel(
    private val getMobilityNetworkStatusUseCase: GetMobilityNetworkStatusUseCase,
    private val getLocationFlowUseCase: GetLocationFlowUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = VehicleListUiState())
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<VehicleListUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<VehicleListUiEvent> = _uiEventChannel.receiveAsFlow()

    private val refreshMobilityNetworkStatusTrigger = MutableSharedFlow<Unit>(replay = 1)

    internal fun getRowStyling(
        availabilityCount: Int,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ) = getRowStylingUseCase(
        availabilityCount = availabilityCount,
        isSelected = isSelected,
        isDarkMode = isDarkMode,
        onSurface = onSurface,
        surface = surface,
        inverseOnSurface = inverseOnSurface,
    )

    internal fun onRowClick(stationId: String) =
        _uiState.update { uiState ->
            uiState.copy(
                selectedStationId = stationId,
            )
        }

    internal fun onPullToRefresh() {
        _uiState.update { uiState ->
            uiState.copy(
                isRefreshing = true,
            )
        }
        viewModelScope.launch { refreshMobilityNetworkStatusTrigger.emit(Unit) }
    }

    fun onLocationPermissionNotGranted() {
        viewModelScope.launch {
            _uiEventChannel.send(element = LaunchLocationPermissionRequest)
        }

        _uiState.update { uiState ->
            uiState.copy(
                isProgressIndicatorVisible = false,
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

    fun onNaughtyButtonClick() = viewModelScope.launch { _uiEventChannel.send(element = OpenAppSettings) }

    internal fun onLocationPermissionGranted() {
        combineStationListWithUserCoordinates()
        viewModelScope.launch { refreshMobilityNetworkStatusTrigger.emit(Unit) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun combineStationListWithUserCoordinates() {
        val locationFlow: Flow<Coordinates> =
            getLocationFlowUseCase()
                .map { result ->
                    result.fold(
                        onSuccess = { coordinates ->
                            _uiState.update {
                                it.copy(
                                    isErrorMessageVisible = false,
                                    isNaughtyButtonVisible = false,
                                )
                            }
                            coordinates
                        },
                        onFailure = { exception ->
                            handleLocationException(exception = exception)
                            null
                        },
                    )
                }.filterNotNull()

        // fetch stations on refreshTrigger only; re-map on location updates
        refreshMobilityNetworkStatusTrigger
            .flatMapLatest {
                flow {
                    val result = getMobilityNetworkStatusUseCase()
                    result.getOrNull()?.stationList?.let { stationList ->
                        emit(stationList)
                    } ?: run {
                        _uiState.update {
                            it.copy(
                                isProgressIndicatorVisible = false,
                                isRefreshing = false,
                                isErrorMessageVisible = true,
                                errorMessage = result.exceptionOrNull()?.message,
                            )
                        }
                    }
                }
            }.filterNotNull()
            .combine(locationFlow) { stationList, location ->
                stationList
                    .sortedBy { station -> location.distanceTo(destination = station.coordinates).meters }
                    .map { station -> station.toUiModel(userCoordinates = location) }
            }.onEach { sortedStationUiModelList ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = false,
                        mobilityNetworkStationList = sortedStationUiModelList,
                        selectedStationId = uiState.selectedStationId ?: sortedStationUiModelList.firstOrNull()?.id,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun handleLocationException(exception: Throwable) =
        when (exception) {
            is LocationUpdateException.PermissionDenied ->
                viewModelScope.launch { _uiEventChannel.send(element = LaunchLocationPermissionRequest) }

            is LocationUpdateException.PermissionDeniedForever ->
                viewModelScope.launch { _uiEventChannel.send(element = OpenAppSettings) }

            is LocationUpdateException.NoTracking ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isErrorMessageVisible = true,
                        errorMessage = "Location tracking is OFF",
                    )
                }
            is LocationUpdateException.Waiting ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isErrorMessageVisible = true,
                        errorMessage = "Location tracking is waiting on fix",
                    )
                }
            else ->
                _uiState.update { uiState ->
                    uiState.copy(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = true,
                        errorMessage = "${exception.message}",
                    )
                }
        }
}

@KoverExclude
internal data class VehicleListUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val isErrorMessageVisible: Boolean = false,
    val isNaughtyButtonVisible: Boolean = false,
    val errorMessage: String? = null,
    val selectedStationId: String? = null,
    val selectedRowBackground: Color = Transparent,
    val mobilityNetworkStationList: List<StationUiModel> = emptyList(),
)

@KoverExclude
internal sealed class VehicleListUiEvent {
    object OpenAppSettings : VehicleListUiEvent()

    object LaunchLocationPermissionRequest : VehicleListUiEvent()
}

internal fun Duration.toDisplayString(): String =
    when (inWholeMinutes) {
        in 0..59 -> "~${inWholeMinutes}min"
        else -> "> 1h"
    }
