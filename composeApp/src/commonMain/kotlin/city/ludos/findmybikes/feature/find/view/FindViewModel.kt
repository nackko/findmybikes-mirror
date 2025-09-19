/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import androidx.annotation.VisibleForTesting
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.DestinationSheetVisibilityUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListAgeDurationUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListLastUpdatedInstantUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsCityBikEsRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsMobilityNetworkStatusOutdatedUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetIsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.UpdateDestinationSheetVisibilityUseCase
import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.EXPANDED
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.FULLSCREEN
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Address
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Place
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Station
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadDisplayString
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.DiscardPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SavePendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Error
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Success
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkIdUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.LoadNearestMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.RefreshMobilityNetworkStatusUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.StartLocationUpdateUseCase
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.feature.find.ui.component.StatusText
import city.ludos.findmybikes.feature.find.view.FindUiEvent.ExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.HideBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.OpenAppSettings
import city.ludos.findmybikes.feature.find.view.FindUiEvent.SetPagerSelection
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.downloading
import findmybikes.composeapp.generated.resources.il_y_a
import findmybikes.composeapp.generated.resources.moments
import findmybikes.composeapp.generated.resources.no_favorite
import findmybikes.composeapp.generated.resources.pull_to_refresh
import findmybikes.composeapp.generated.resources.wait_location_fix
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.delay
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
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class, ExperimentalCoroutinesApi::class)
internal class FindViewModel(
    private val startUserLocationUpdateUseCase: StartLocationUpdateUseCase,
    private val getUserOriginFlowUseCase: GetUserOriginFlowUseCase,
    getCurrentMobilityNetworkIdUseCase: GetCurrentMobilityNetworkIdUseCase,
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val loadNearestMobilityNetworkStatusUseCase: LoadNearestMobilityNetworkStatusUseCase,
    private val setTabSelectionUseCase: SetTabSelectionUseCase,
    private val getTabSelectionFlowUseCase: GetTabSelectionFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val autoSelectTripOriginStationUseCase: AutoSelectTripOriginStationUseCase,
    private val setOptimalTripUseCase: SetOptimalTripUseCase,
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
    getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val clearTripUseCase: ClearTripUseCase,
    private val getMobilityNetworkStationListLastUpdatedInstantUseCase: GetMobilityNetworkStationListLastUpdatedInstantUseCase,
    private val getMobilityNetworkStationListAgeDurationUseCase: GetMobilityNetworkStationListAgeDurationUseCase,
    private val isMobilityNetworkStatusOutdatedUseCase: IsMobilityNetworkStatusOutdatedUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
    isCityBikEsRequestInFlightUseCase: IsCityBikEsRequestInFlightUseCase,
    private val addFavoriteUseCase: AddFavoriteUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
    private val getFavoriteListUseCase: GetFavoriteListFlowUseCase,
    private val destinationSheetVisibilityUseCase: DestinationSheetVisibilityUseCase,
    private val updateDestinationSheetVisibilityUseCase: UpdateDestinationSheetVisibilityUseCase,
    private val isFavoriteListInEditModeUseCase: IsFavoriteListInEditModeUseCase,
    private val setIsFavoriteListInEditModeUseCase: SetIsFavoriteListInEditModeUseCase,
    private val getEditingFavoriteIdUseCase: GetEditingFavoriteIdUseCase,
    private val hasPendingFavoriteChangesUseCase: HasPendingFavoriteChangesUseCase,
    private val savePendingFavoriteChangesUseCase: SavePendingFavoriteChangesUseCase,
    private val discardPendingFavoriteChangesUseCase: DiscardPendingFavoriteChangesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = FindUiState())
    val uiState: StateFlow<FindUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<FindUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<FindUiEvent> = _uiEventChannel.receiveAsFlow()

    private var statusUpdateJob: Job? = null

    private val searchState: StateFlow<SearchState> =
        getSearchResultFlowUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = Idle,
            )

    private val tripDestinationFlow: StateFlow<TripStep.Destination?> =
        getTripDestinationUseCase()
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

    private val destinationSheetVisibility: StateFlow<DestinationSheetVisibility> =
        destinationSheetVisibilityUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = EXPANDED,
            )

    private val favoriteList: StateFlow<List<Favorite>> =
        getCurrentMobilityNetworkDetailsFlowUseCase()
            .filterNotNull()
            .flatMapLatest { mobilityNetworkDetails ->
                getFavoriteListUseCase(mobilityNetworkId = mobilityNetworkDetails.id)
            }.stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = emptyList(),
            )

    private val currentMobilityNetworkId: StateFlow<String> =
        getCurrentMobilityNetworkIdUseCase()
            .filterNotNull()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = "",
            )

    private val isCityBikEsRequestInFlight: StateFlow<Boolean> =
        isCityBikEsRequestInFlightUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = false,
            )

    init {
        loadMobilityNetworkAndSelectTripOriginStation()
        observeTabSelection()
        observeDestinationSheetVisibility()
        observeEditingFavoriteId()
        observeTripDestination()
        observeCurrentMobilityNetworkDetails()
        observeMobilityNetworkStationUpdate()
        observeCityBikEs()
        startPeriodicStatusBarUpdates()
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

            getUserOriginFlowUseCase()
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
                if (tripDestinationFlow.value == null) {
                    _uiEventChannel.send(ExpandBottomSheet)
                }
            }
        }
    }

    internal fun onResume() {
        viewModelScope.launch {
            if (isMobilityNetworkStatusOutdatedUseCase()) {
                refreshMobilityNetworkStatusUseCase(
                    allowLocalData = false,
                )
            }
        }
    }

    internal fun onSearchResultClick(searchResultId: String) {
        viewModelScope.launch {
            _uiEventChannel.send(HideBottomSheet)
        }

        val searchResultState = searchState.value
        when (searchResultState) {
            is Error,
            Idle,
            Loading,
            -> { /* no op */ }
            is Success -> {
                searchResultState.resultList
                    .find { searchResult -> searchResult.id == searchResultId }
                    ?.let { searchResult ->
                        when (searchResult) {
                            // todo: FMB-172 -- SearchResult has a TripStep.Destination member
                            is Address ->
                                searchResult.address?.let { address ->
                                    TripStep.Destination.DestinationAddress(
                                        coordinates = searchResult.coordinates,
                                        address = searchResult.address,
                                        name = searchResult.address.toHouseNumberAndRoadDisplayString(),
                                    )
                                }
                            is Place ->
                                TripStep.Destination.DestinationPlace(
                                    coordinates = searchResult.coordinates,
                                    name = searchResult.name,
                                    address = searchResult.address,
                                )
                            is Station ->
                                TripStep.Destination.DestinationStation(
                                    coordinates = searchResult.coordinates,
                                    name = searchResult.name,
                                    stationId = searchResult.id,
                                )
                        }?.let { destination ->
                            setTripDestinationUseCase(
                                destination =
                                destination,
                            )
                            viewModelScope.launch {
                                val isFavorite =
                                    isFavoriteDestinationFlowUseCase(
                                        mobilityNetworkId = currentMobilityNetworkId.value,
                                        destination = destination,
                                    ).first()

                                setOptimalTripUseCase()

                                _uiState.update { previousUiState ->
                                    previousUiState.copy(
                                        isClearFloatingActionButtonVisible = true,
                                        isAddFavoriteFloatingActionButtonVisible =
                                            !isFavorite,
                                        isTripRecapVisible = true,
                                    )
                                }
                            }
                        }
                    }
            }
        }
    }

    internal fun onFavoriteClick(favoriteId: FavoriteId) {
        viewModelScope.launch {
            _uiEventChannel.send(HideBottomSheet)
        }

        favoriteList.value
            .find { favorite -> favorite.id == favoriteId } // could be replaced by a database query?
            ?.let { favorite ->
                setTripDestinationUseCase(
                    destination = favorite.destination,
                )
                viewModelScope.launch {
                    setOptimalTripUseCase()

                    _uiState.update { previousUiState ->
                        previousUiState.copy(
                            isClearFloatingActionButtonVisible = true,
                            isAddFavoriteFloatingActionButtonVisible = false,
                            isTripRecapVisible = true,
                        )
                    }
                }
            }
    }

    internal fun onDestinationSheetFullscreenChange(isFullscreen: Boolean) {
        when {
            isFullscreen -> updateDestinationSheetVisibilityUseCase(visibility = FULLSCREEN)
            destinationSheetVisibility.value != HIDDEN -> updateDestinationSheetVisibilityUseCase(visibility = EXPANDED)
        }
    }

    internal fun onDestinationSheetDidExpand() = updateDestinationSheetVisibilityUseCase(visibility = EXPANDED)

    internal fun onDestinationSheetDidHide() = updateDestinationSheetVisibilityUseCase(visibility = HIDDEN)

    internal fun onClearButtonClick() {
        viewModelScope.launch {
            clearTripUseCase()

            _uiEventChannel.send(ExpandBottomSheet)
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    isClearFloatingActionButtonVisible = false,
                    isAddFavoriteFloatingActionButtonVisible = false,
                    isTripRecapVisible = false,
                )
            }
        }
    }

    internal fun onAddFavoriteButtonClick() {
        viewModelScope.launch {
            tripDestinationFlow.value?.let { destination ->
                addFavoriteUseCase(
                    mobilityNetworkId = currentMobilityNetworkId.value,
                    favoriteDestination = destination,
                )

                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        isAddFavoriteFloatingActionButtonVisible = false,
                    )
                }
            }
        }
    }

    fun onEditFavoriteListButtonClick() {
        _uiState.update { previousState ->
            previousState.copy(
                isDestinationSheetSwipeEnabled = false,
            )
        }

        setIsFavoriteListInEditModeUseCase(isInEditMode = true)
    }

    fun onDiscardFavoriteListPendingChangesClick() {
        _uiState.update { previousState ->
            previousState.copy(
                isDestinationSheetSwipeEnabled = true,
            )
        }
        setIsFavoriteListInEditModeUseCase(isInEditMode = false)
        viewModelScope.launch {
            discardPendingFavoriteChangesUseCase()
        }
    }

    fun onSaveFavoriteListPendingChangesClick() {
        _uiState.update { previousState ->
            previousState.copy(
                isDestinationSheetSwipeEnabled = true,
            )
        }

        setIsFavoriteListInEditModeUseCase(isInEditMode = false)

        viewModelScope.launch {
            savePendingFavoriteChangesUseCase()
        }
    }

    private fun observeDestinationSheetVisibility() {
        destinationSheetVisibilityUseCase()
            .onEach { visibility ->
                setIsFavoriteListInEditModeUseCase(isInEditMode = false)

                if (visibility == HIDDEN && tripDestinationFlow.value == null) {
                    _uiEventChannel.send(SetPagerSelection(selection = ORIGIN))
                }
            }.launchIn(viewModelScope)
    }

    private fun observeEditingFavoriteId() {
        combine(
            isFavoriteListInEditModeUseCase(), // edit mode on/off
            getEditingFavoriteIdUseCase(), // which item is being edited (null when none)
            destinationSheetVisibilityUseCase(), // EXPANDED / FULLSCREEN / HIDDEN
            favoriteList, // current favorites for active network
            hasPendingFavoriteChangesUseCase(),
        ) { isInEditMode, editingFavoriteId, visibility, favorites, hasPending ->
            val hasFavorites = favorites.isNotEmpty()
            _uiState.update { prev ->
                prev.copy(
                    isFavoriteListSaveFabVisible =
                        editingFavoriteId == null &&
                            isInEditMode &&
                            hasPending &&
                            visibility == EXPANDED,
                    isFavoriteListDiscardFabVisible =
                        editingFavoriteId == null &&
                            isInEditMode &&
                            visibility == EXPANDED,
                    isEditFavoriteListFabVisible =
                        editingFavoriteId == null &&
                            !isInEditMode &&
                            visibility == EXPANDED &&
                            hasFavorites,
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun observeTabSelection() {
        getTabSelectionFlowUseCase()
            .onEach { selection ->
                tripDestinationFlow.value?.let { destination ->
                    val isFavorite =
                        isFavoriteDestinationFlowUseCase(
                            mobilityNetworkId = currentMobilityNetworkId.value,
                            destination = destination,
                        ).first()

                    _uiState.update { previousUiState ->
                        previousUiState.copy(
                            isClearFloatingActionButtonVisible = selection == DESTINATION,
                            isAddFavoriteFloatingActionButtonVisible =
                                selection == DESTINATION &&
                                    !isFavorite,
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

    private fun observeMobilityNetworkStationUpdate() {
        getMobilityNetworkStationListLastUpdatedInstantUseCase()
            .onEach { _ ->
                updateStatusBar()
            }.launchIn(viewModelScope)
    }

    private fun observeCityBikEs() {
        isCityBikEsRequestInFlight
            .onEach { isRequestInFlight ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        statusBarText = buildStatusBarText(),
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun startPeriodicStatusBarUpdates() {
        statusUpdateJob =
            viewModelScope.launch {
                while (isActive) {
                    delay(duration = STATUS_BAR_REFRESH_INTERVAL_SECOND.seconds)

                    updateStatusBar()
                }
            }
    }

    private suspend fun updateStatusBar() {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                statusBarText = buildStatusBarText(),
                statusBarBackgroundColor =
                    if (isMobilityNetworkStatusOutdatedUseCase()) {
                        Colors.secondaryDark
                    } else {
                        Colors.primaryDark
                    },
            )
        }
    }

    private suspend fun buildStatusBarText(): StatusText =
        if (isCityBikEsRequestInFlight.value) {
            StatusText.Plain(stringResource = Res.string.downloading)
        } else {
            when (val ageMinutes = getMobilityNetworkStationListAgeDurationUseCase()?.inWholeMinutes) {
                null -> StatusText.Plain(stringResource = Res.string.no_favorite)
                0L ->
                    StatusText.Compounded(
                        args =
                            listOf(
                                "",
                                StatusText.Plain(Res.string.moments),
                                getStatusBarPostfix(),
                            ),
                    )
                else ->
                    StatusText.Compounded(
                        args =
                            listOf(
                                StatusText.Plain(Res.string.il_y_a),
                                "$ageMinutes min",
                                getStatusBarPostfix(),
                            ),
                    )
            }
        }

    private fun getStatusBarPostfix() =
        when (tabSelection.value) {
            ORIGIN -> StatusText.Plain(Res.string.pull_to_refresh)
            DESTINATION -> {
                if (tripDestinationFlow.value == null) {
                    ""
                } else {
                    StatusText.Plain(Res.string.pull_to_refresh)
                }
            }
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
                        statusBarText = StatusText.Plain(Res.string.wait_location_fix),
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

    @VisibleForTesting
    internal fun stopPeriodicUpdates() {
        statusUpdateJob?.cancel()
    }
}

@KoverExclude
internal data class FindUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val topBarTitleMobilityNetworkName: String? = null,
    val topBarSubtitleCity: String? = null,
    val topBarSubtitleCountry: String? = null,
    val topBarSubtitle: String? = null,
    val statusBarText: StatusText? = null,
    val statusBarBackgroundColor: Color = Colors.primaryDark,
    val isErrorMessageVisible: Boolean = false,
    val isDestinationSheetSwipeEnabled: Boolean = true,
    val isClearFloatingActionButtonVisible: Boolean = false,
    val isAddFavoriteFloatingActionButtonVisible: Boolean = false,
    val isEditFavoriteListFabVisible: Boolean = false,
    val isFavoriteListSaveFabVisible: Boolean = false,
    val isFavoriteListDiscardFabVisible: Boolean = false,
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

    class SetPagerSelection(
        val selection: TabSelection,
    ) : FindUiEvent()
}

private const val LOCATION_REQUEST_INTERVAL_MILLIS = 3000L
private const val STATUS_BAR_REFRESH_INTERVAL_SECOND = 1
