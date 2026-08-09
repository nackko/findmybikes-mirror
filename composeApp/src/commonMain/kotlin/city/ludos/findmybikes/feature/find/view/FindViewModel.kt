/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.ClearTripUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListAgeDurationUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetMobilityNetworkStationListLastUpdatedInstantUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetOriginStationFilterActiveFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.GetTabSelectionFlowUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsMobilityNetworkStatusOutdatedUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsNetworkRequestInFlightUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetIsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetTabSelectionUseCase
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.NoTracking
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.domain.UserLocationUpdateException.Waiting
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.EXPANDED
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.HIDDEN
import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility.PARTIALLY_EXPANDED
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.DESTINATION
import city.ludos.findmybikes.core.domain.appstate.entity.TabSelection.ORIGIN
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.favorite.domain.usecase.DiscardPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SavePendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Error
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Success
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetOptimalTripUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchStateFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase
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
import city.ludos.findmybikes.feature.find.view.FindUiEvent.PartialExpandBottomSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.PartiallyExpandInfoSheet
import city.ludos.findmybikes.feature.find.view.FindUiEvent.SetPagerSelection
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.downloading
import findmybikes.composeapp.generated.resources.il_y_a
import findmybikes.composeapp.generated.resources.moments
import findmybikes.composeapp.generated.resources.no_favorite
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.takeWhile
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
    private val getOriginStationFilterActiveFlowUseCase: GetOriginStationFilterActiveFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val autoSelectTripOriginStationUseCase: AutoSelectTripOriginStationUseCase,
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
    private val getOptimalTripUseCase: GetOptimalTripUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    getSearchStateFlowUseCase: GetSearchStateFlowUseCase,
    private val clearTripUseCase: ClearTripUseCase,
    private val getMobilityNetworkStationListLastUpdatedInstantUseCase: GetMobilityNetworkStationListLastUpdatedInstantUseCase,
    private val getMobilityNetworkStationListAgeDurationUseCase: GetMobilityNetworkStationListAgeDurationUseCase,
    private val isMobilityNetworkStatusOutdatedUseCase: IsMobilityNetworkStatusOutdatedUseCase,
    private val refreshMobilityNetworkStatusUseCase: RefreshMobilityNetworkStatusUseCase,
    isNetworkRequestInFlightUseCase: IsNetworkRequestInFlightUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
    private val getFavoriteListUseCase: GetFavoriteListFlowUseCase,
    isFavoriteListInEditModeUseCase: IsFavoriteListInEditModeUseCase,
    private val setIsFavoriteListInEditModeUseCase: SetIsFavoriteListInEditModeUseCase,
    private val getEditingFavoriteIdUseCase: GetEditingFavoriteIdUseCase,
    hasPendingFavoriteChangesUseCase: HasPendingFavoriteChangesUseCase,
    private val savePendingFavoriteChangesUseCase: SavePendingFavoriteChangesUseCase,
    private val discardPendingFavoriteChangesUseCase: DiscardPendingFavoriteChangesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = FindUiState())
    val uiState: StateFlow<FindUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<FindUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<FindUiEvent> = _uiEventChannel.receiveAsFlow()

    private var statusUpdateJob: Job? = null

    private val isNaughtyButtonVisible: MutableStateFlow<Boolean> = MutableStateFlow(false)

    private val searchState: StateFlow<SearchState> =
        getSearchStateFlowUseCase()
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

    private val isCityBikEsRequestInFlight: StateFlow<Boolean> =
        isNetworkRequestInFlightUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = false,
            )

    private val isFavoriteListInEditMode: StateFlow<Boolean> =
        isFavoriteListInEditModeUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = false,
            )

    private val hasFavoriteListPendingChanges: StateFlow<Boolean> =
        hasPendingFavoriteChangesUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = false,
            )

    private val destinationSheetVisibility: MutableStateFlow<DestinationSheetVisibility> =
        MutableStateFlow(PARTIALLY_EXPANDED)

    init {
        loadMobilityNetworkAndSelectTripOriginStation()
        observeTabSelection()
        observeDestinationSheetVisibility()
        observeFavoriteEdition()
        observeTripDestination()
        observeCurrentMobilityNetworkDetails()
        observeMobilityNetworkStationUpdate()
        observeCityBikEs()
        startPeriodicStatusBarUpdates()
        observeOptimalTrip()
        observeUserOrigin()
        observeOriginStationFilterActivity()
    }

    // The origin filter owns this flag (single writer in OriginListViewModel); an
    // active filter collapses the map so the keyboard never covers the list.
    private fun observeOriginStationFilterActivity() {
        getOriginStationFilterActiveFlowUseCase()
            .distinctUntilChanged()
            .onEach { isActive ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        isMapCollapsed = isActive,
                    )
                }
            }.launchIn(viewModelScope)
    }

    fun onLocationPermissionNotGranted() {
        viewModelScope.launch {
            _uiEventChannel.send(element = FindUiEvent.LaunchLocationPermissionRequest)
        }

        isNaughtyButtonVisible.value = true

        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = true,
            )
        }
        viewModelScope.launch {
            _uiEventChannel.send(HideBottomSheet)
        }
    }

    fun onLocationPermissionDenied() {
        isNaughtyButtonVisible.value = true
        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = true,
            )
        }
        viewModelScope.launch {
            _uiEventChannel.send(HideBottomSheet)
        }
    }

    fun onLocationPermissionGranted() {
        viewModelScope.launch {
            startUserLocationUpdateUseCase(intervalMillis = LOCATION_REQUEST_INTERVAL_MILLIS)
        }

        isNaughtyButtonVisible.value = false

        _uiState.update { uiState ->
            uiState.copy(
                isNaughtyButtonVisible = false,
            )
        }
    }

    fun onBackPress() {
        when {
            isFavoriteListInEditMode.value -> {
                onDiscardFavoriteListPendingChangesClick()
            }
            destinationSheetVisibility.value == EXPANDED -> {
                viewModelScope.launch {
                    _uiEventChannel.send(PartialExpandBottomSheet)
                }
            }
            destinationSheetVisibility.value == PARTIALLY_EXPANDED -> {
                _uiState.update { currentState ->
                    currentState.copy(
                        isExitOnBack = true,
                    )
                }
                viewModelScope.launch {
                    _uiEventChannel.send(HideBottomSheet)
                }
            }
            tabSelection.value == ORIGIN -> {
                viewModelScope.launch {
                    _uiEventChannel.send(SetPagerSelection(selection = DESTINATION))
                }
            }
            tabSelection.value == DESTINATION && tripDestinationFlow.value != null -> {
                onClearButtonClick()
            }
        }
    }

    fun onListNameHeaderClick() {
        onClearButtonClick()

        viewModelScope.launch {
            _uiEventChannel.send(SetPagerSelection(selection = DESTINATION))
        }
    }

    fun onNaughtyButtonClick() = viewModelScope.launch { _uiEventChannel.send(element = OpenAppSettings) }

    fun onPageSelected(newPage: TabSelection) {
        setTabSelectionUseCase(newPage)

        viewModelScope.launch {
            if (newPage == ORIGIN) {
                _uiEventChannel.send(HideBottomSheet)
            } else {
                if (!isNaughtyButtonVisible.value && tripDestinationFlow.value == null) {
                    _uiEventChannel.send(PartialExpandBottomSheet)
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
                        val destination = searchResult.asTripStepDestination()

                        setTripDestinationUseCase(
                            destination =
                            destination,
                        )

                        _uiState.update { previousUiState ->
                            previousUiState.copy(
                                fabVisibilityState =
                                    getFabVisibilityState(
                                        isSearch = false,
                                    ),
                            )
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

                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        fabVisibilityState =
                            getFabVisibilityState(
                                isSearch = false,
                            ),
                    )
                }
            }
    }

    internal fun onDestinationSheetDidExpand() {
        destinationSheetVisibility.value = EXPANDED
    }

    internal fun onDestinationSheetDidPartialExpand() {
        destinationSheetVisibility.value = PARTIALLY_EXPANDED
    }

    internal fun onDestinationSheetDidHide() {
        destinationSheetVisibility.value = HIDDEN
    }

    internal fun onInfoSheetDidHide() {
        _uiState.update { currentState ->
            currentState.copy(
                isInfoSheetVisible = false,
            )
        }
    }

    internal fun onAppBarInfoButtonClick() {
        _uiState.update { currentState ->
            currentState.copy(
                isInfoSheetVisible = true,
            )
        }
        viewModelScope.launch {
            _uiEventChannel.send(PartiallyExpandInfoSheet)
        }
    }

    internal fun onClearButtonClick() {
        clearTripUseCase()
        _uiState.update { previousUiState ->
            previousUiState.copy(
                fabVisibilityState =
                    getFabVisibilityState(
                        isSearch = false,
                    ),
            )
        }
        viewModelScope.launch {
            autoSelectTripOriginStationUseCase()
            _uiEventChannel.send(PartialExpandBottomSheet)
        }
    }

    internal fun onRefreshButtonClick() {
        _uiState.update { uiState ->
            uiState.copy(
                isRefreshFabEnabled = false,
                isRefreshFabAnimationCircular = true,
            )
        }
        viewModelScope.launch {
            refreshMobilityNetworkStatusUseCase(
                allowLocalData = false,
            )
            _uiState.update { prev ->
                prev.copy(
                    isRefreshFabEnabled = true,
                    isRefreshFabAnimationCircular = false,
                )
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

        viewModelScope.launch {
            _uiEventChannel.send(ExpandBottomSheet)
        }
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

    internal fun onSearchFieldFocusChange(isFocused: Boolean) {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                isDestinationSheetSwipeEnabled = !isFocused,
                fabVisibilityState =
                    getFabVisibilityState(
                        isSearch = isFocused,
                    ),
            )
        }
        viewModelScope.launch {
            when {
                isFocused -> _uiEventChannel.send(ExpandBottomSheet)
                !isFocused &&
                    tripDestinationFlow.value == null &&
                    !_uiState.value.isProgressIndicatorVisible -> _uiEventChannel.send(PartialExpandBottomSheet)
            }
        }
    }

    private fun observeDestinationSheetVisibility() {
        destinationSheetVisibility
            .onEach { visibility ->

                if (visibility == HIDDEN && tripDestinationFlow.value == null) {
                    _uiEventChannel.send(SetPagerSelection(selection = ORIGIN))
                }
            }.launchIn(viewModelScope)
    }

    private fun observeFavoriteEdition() {
        combine(
            isFavoriteListInEditMode, // edit mode on/off
            getEditingFavoriteIdUseCase(), // which item is being edited (null when none)
            destinationSheetVisibility, // EXPANDED / PARTIALLY_EXPANDED / HIDDEN
            favoriteList, // current favorites for active network
            hasFavoriteListPendingChanges,
        ) { _, _, _, _, _ ->
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    fabVisibilityState =
                        getFabVisibilityState(
                            isSearch = false,
                        ),
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun observeTabSelection() {
        tabSelection
            .onEach { selection ->
                val destination = tripDestinationFlow.value
                val isTripOriginRecapVisible =
                    when (selection) {
                        DESTINATION -> destination == null
                        ORIGIN -> false
                    }

                _uiState.update { prev ->
                    prev.copy(
                        isTripOriginRecapVisible = isTripOriginRecapVisible,
                        fabVisibilityState =
                            getFabVisibilityState(
                                isSearch = false,
                            ),
                        isExitOnBack = selection == ORIGIN && tripDestinationFlow.value == null,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeTripDestination() {
        tripDestinationFlow
            .onEach { destination ->
                _uiState.update { prev ->
                    prev.copy(
                        isTripOriginRecapVisible =
                            when (tabSelection.value) {
                                DESTINATION -> destination == null
                                ORIGIN -> false
                            },
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeCurrentMobilityNetworkDetails() {
        getCurrentMobilityNetworkDetailsFlowUseCase()
            .onEach { mobilityNetworkDetails ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        topBarTitleMobilityNetworkName = mobilityNetworkDetails?.name.orEmpty(),
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeMobilityNetworkStationUpdate() {
        getMobilityNetworkStationListLastUpdatedInstantUseCase()
            .onEach { _ ->
                updateStatusBar()
                if (tripDestinationFlow.value == null) {
                    autoSelectTripOriginStationUseCase()
                }
            }.launchIn(viewModelScope)
    }

    private fun observeUserOrigin() {
        getUserOriginFlowUseCase()
            .onEach { result ->
                _uiState.update { state ->
                    state.copy(isProgressIndicatorVisible = result.isFailure)
                }
            }.takeWhile { result -> result.isFailure }
            .launchIn(viewModelScope)
    }

    private fun observeOptimalTrip() {
        getOptimalTripUseCase()
            .onEach { optimalTrip ->
                if (optimalTrip != null) {
                    setTripOriginStationUseCase((optimalTrip.firstLeg as? TripLeg.Defined)?.arrival as? TripStep.OriginStationStep)
                    setTripDestinationStationUseCase(
                        (optimalTrip.secondLeg as? TripLeg.Defined)?.arrival as? TripStep.DestinationStationStep,
                    )
                }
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
                isDataOutdated = isMobilityNetworkStatusOutdatedUseCase(),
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
                            ),
                    )
                else ->
                    StatusText.Compounded(
                        args =
                            listOf(
                                StatusText.Plain(Res.string.il_y_a),
                                "$ageMinutes min",
                            ),
                    )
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

    private fun getFabVisibilityState(isSearch: Boolean): FabVisibilityState =
        when (tabSelection.value) {
            ORIGIN -> {
                FabVisibilityState(
                    refresh = true,
                )
            }
            DESTINATION -> {
                if (tripDestinationFlow.value != null) {
                    FabVisibilityState(
                        clear = true,
                        refresh = true,
                    )
                } else {
                    when {
                        !isFavoriteListInEditMode.value -> {
                            FabVisibilityState(
                                edit = favoriteList.value.isNotEmpty() && !isSearch,
                            )
                        }
                        !hasFavoriteListPendingChanges.value -> {
                            FabVisibilityState(
                                discard = true,
                            )
                        }
                        else -> {
                            FabVisibilityState(
                                confirm = true,
                                discard = true,
                            )
                        }
                    }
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
internal data class FabVisibilityState(
    val clear: Boolean = false,
    val refresh: Boolean = false,
    val edit: Boolean = false,
    val confirm: Boolean = false,
    val discard: Boolean = false,
)

@KoverExclude
internal data class FindUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val topBarTitleMobilityNetworkName: String = "",
    val statusBarText: StatusText? = null,
    val isDataOutdated: Boolean = false,
    val isErrorMessageVisible: Boolean = false,
    val isDestinationSheetSwipeEnabled: Boolean = true,
    val fabVisibilityState: FabVisibilityState = FabVisibilityState(),
    val isRefreshFabEnabled: Boolean = true,
    val isRefreshFabAnimationCircular: Boolean = false,
    val isTripOriginRecapVisible: Boolean = true,
    val isMapCollapsed: Boolean = false,
    val isInfoSheetVisible: Boolean = false,
    val tripRecap: TripUiModel? = null,
    val isNaughtyButtonVisible: Boolean = false,
    val isExitOnBack: Boolean = false,
    val errorMessage: String? = null,
)

@KoverExclude
internal sealed class FindUiEvent {
    object OpenAppSettings : FindUiEvent()

    object LaunchLocationPermissionRequest : FindUiEvent()

    object ExpandBottomSheet : FindUiEvent()

    object PartialExpandBottomSheet : FindUiEvent()

    object HideBottomSheet : FindUiEvent()

    object PartiallyExpandInfoSheet : FindUiEvent()

    class SetPagerSelection(
        val selection: TabSelection,
    ) : FindUiEvent()
}

private const val LOCATION_REQUEST_INTERVAL_MILLIS = 3000L
private const val STATUS_BAR_REFRESH_INTERVAL_SECOND = 1
