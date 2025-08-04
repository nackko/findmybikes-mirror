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
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class FindViewModel(
    private val startUserLocationUpdateUseCase: StartLocationUpdateUseCase,
    private val getUserLocationFlowUseCase: GetUserOriginFlowUseCase,
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val loadNearestMobilityNetworkStatusUseCase: LoadNearestMobilityNetworkStatusUseCase,
    private val setTabSelectionUseCase: SetTabSelectionUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val autoSelectTripOriginStationUseCase: AutoSelectTripOriginStationUseCase,
    private val setOptimalTripUseCase: SetOptimalTripUseCase,
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
    private val getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val clearTripUseCase: ClearTripUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = FindUiState())
    val uiState: StateFlow<FindUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<FindUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<FindUiEvent> = _uiEventChannel.receiveAsFlow()

    init {
        loadMobilityNetworkAndSelectTripOriginStation()
        observeTabSelection()
        observeTripDestination()
        observeCurrentMobilityNetworkDetails()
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
                if (getTripDestinationUseCase().value == null) {
                    _uiEventChannel.send(ExpandBottomSheet)
                }
            }
        }
    }

    internal fun onSearchResultClick(searchResultId: String) {
        viewModelScope.launch {
            getSearchResultFlowUseCase()
                .value
                .getOrNull()
                ?.find { searchResult ->
                    searchResult.id == searchResultId
                }?.let { searchResult ->
                    setTripDestinationUseCase(
                        destination =
                            TripStep.Destination(
                                coordinates = searchResult.coordinates,
                                name = searchResult.name,
                                address = searchResult.address,
                            ),
                    )
                    setOptimalTripUseCase()
                }
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    isClearFloatingActionButtonVisible = true,
                    isTripRecapVisible = true,
                )
            }
        }
    }

    internal fun onClearButtonClick() {
        viewModelScope.launch {
            clearTripUseCase()

            _uiEventChannel.send(ExpandBottomSheet)
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    isClearFloatingActionButtonVisible = false,
                    isTripRecapVisible = false,
                )
            }
        }
    }

    private fun observeTabSelection() {
        getTabSelectionFlowUseCase()
            .onEach { selection ->
                if (getTripDestinationUseCase().value != null) {
                    _uiState.update { previousUiState ->
                        previousUiState.copy(
                            isClearFloatingActionButtonVisible = selection == DESTINATION,
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun observeTripDestination() {
        getTripDestinationUseCase()
            .onEach { destination ->
                _uiState.update { prev ->
                    prev.copy(
                        isTripOriginRecapVisible = destination == null,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeCurrentMobilityNetworkDetails() {
        getCurrentMobilityNetworkDetailsFlowUseCase()
            .onEach { mobilityNetworkDetails ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        topBarTitleMobilityNetworkName = mobilityNetworkDetails?.name,
                        topBarSubtitleCity = mobilityNetworkDetails?.city,
                        topBarSubtitleCountry = mobilityNetworkDetails?.country,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun loadMobilityNetworkAndSelectTripOriginStation() {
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
                    autoSelectTripOriginStationUseCase()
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
                        isErrorMessageVisible = true,
                        errorMessage = "${exception.message}",
                    )
                }
        }
}

@KoverExclude
internal data class FindUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val topBarTitleMobilityNetworkName: String? = null,
    val topBarSubtitleCity: String? = null,
    val topBarSubtitleCountry: String? = null,
    val topBarSubtitle: String? = null,
    val isErrorMessageVisible: Boolean = false,
    val isClearFloatingActionButtonVisible: Boolean = false,
    val isTripOriginRecapVisible: Boolean = true,
    val isTripRecapVisible: Boolean = false,
    val tripRecap: TripUiModel? = null,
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
