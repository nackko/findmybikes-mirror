/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class FindViewModel(
    private val startLocationUpdateUseCase: StartLocationUpdateUseCase,
    private val getLocationFlowUseCase: GetLocationFlowUseCase,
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
            loadNearestMobilityNetworkStatusUseCase().onFailure { exception ->
                _uiState.update { previousState ->
                    previousState.copy(
                        isProgressIndicatorVisible = false,
                        isErrorMessageVisible = true,
                        errorMessage = exception.message,
                    )
                }
            }
        }
    }

    fun onLocationPermissionNotGranted() {
        viewModelScope.launch {
            _uiEventChannel.send(element = FindUiEvent.LaunchLocationPermissionRequest)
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

    fun onLocationPermissionGranted() {
        viewModelScope.launch {
            startLocationUpdateUseCase(intervalMillis = LOCATION_REQUEST_INTERVAL_MILLIS)

            getLocationFlowUseCase()
                .collect { result ->
                    result.fold(
                        onSuccess = { _ ->
                            _uiState.update { uiState ->
                                uiState.copy(
                                    isProgressIndicatorVisible = false,
                                    isRefreshing = false,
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
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        isErrorMessageVisible = true,
                        errorMessage = "${exception.message}",
                    )
                }
        }
}

@KoverExclude
internal data class FindUiState(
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
internal sealed class FindUiEvent {
    object OpenAppSettings : FindUiEvent()

    object LaunchLocationPermissionRequest : FindUiEvent()

    object ExpandBottomSheet : FindUiEvent()

    object HideBottomSheet : FindUiEvent()
}

private const val LOCATION_REQUEST_INTERVAL_MILLIS = 3000L
