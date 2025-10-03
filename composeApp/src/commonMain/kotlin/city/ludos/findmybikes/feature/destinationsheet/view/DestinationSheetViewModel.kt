/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.domain.usecase.GetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Alpha.TWENTY_FIVE_PERCENT
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Address
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Place
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Station
import city.ludos.findmybikes.core.domain.location.entity.toCompleteDisplayString
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadDisplayString
import city.ludos.findmybikes.core.favorite.data.repository.generateFavoriteId
import city.ludos.findmybikes.core.favorite.domain.usecase.AddFavoriteUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.HasPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.favorite.domain.usecase.SetPendingFavoriteChangesUseCase
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.entity.SearchState.Success
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchStateFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import city.ludos.findmybikes.feature.destinationsheet.ui.component.SearchResultId
import city.ludos.findmybikes.feature.destinationsheet.view.DestinationSheetUiEvent.ClearFocus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime
import kotlin.time.TimeSource

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class, ExperimentalTime::class)
internal class DestinationSheetViewModel(
    private val submitSearchQueryUseCase: SubmitSearchQueryUseCase,
    getCurrentMobilityNetworkDetailsUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val getFavoriteListFlowUseCase: GetFavoriteListFlowUseCase,
    private val isFavoriteListInEditModeUseCase: IsFavoriteListInEditModeUseCase,
    private val setEditingFavoriteIdUseCase: SetEditingFavoriteIdUseCase,
    val getEditingFavoriteIdUseCase: GetEditingFavoriteIdUseCase,
    private val setPendingFavoriteChangesUseCase: SetPendingFavoriteChangesUseCase,
    private val hasPendingFavoriteChangesUseCase: HasPendingFavoriteChangesUseCase,
    private val addToFavoriteUseCase: AddFavoriteUseCase,
    val getSearchStateFlowUseCase: GetSearchStateFlowUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = DestinationSheetUiState())
    val uiState: StateFlow<DestinationSheetUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<DestinationSheetUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<DestinationSheetUiEvent> = _uiEventChannel.receiveAsFlow()

    private var favoriteDeleteCountdownJob: Job? = null

    private val latestQuery = MutableStateFlow("")
    private val isSearchFieldFocused = MutableStateFlow(false)

    private val currentFavoriteEditId: StateFlow<String?> =
        getEditingFavoriteIdUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )

    private val searchResultList: StateFlow<List<SearchResult>?> =
        getSearchStateFlowUseCase()
            .filterIsInstance<Success>()
            .map { successState ->
                successState.resultList
            }.stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )
    private val currentMobilityNetworkDetails: StateFlow<MobilityNetworkDetails?> =
        getCurrentMobilityNetworkDetailsUseCase()
            .stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = null,
            )

    private val favoriteList: StateFlow<List<Favorite>> =
        currentMobilityNetworkDetails // todo: FMB-171 -- combine
            .filterNotNull()
            .flatMapLatest { mobilityNetworkDetails ->
                getFavoriteListFlowUseCase(mobilityNetworkId = mobilityNetworkDetails.id)
            }.stateIn(
                scope = viewModelScope,
                started = Eagerly,
                initialValue = emptyList(),
            )

    init {
        viewModelScope.launch {
            latestQuery.collectLatest { query ->
                if (query.isBlank()) {
                    clearResults()
                } else {
                    executeSearch(query = query)
                }
            }
        }

        observeFavoriteList()
        observeFavoriteListVisibilityConditions()
        observeFavoriteListEditMode()
        observeFavoriteListPendingChanges()
    }

    internal fun onBackPress() {
        when {
            isSearchFieldFocused.value && latestQuery.value.isNotEmpty() -> onSearchFieldClearButtonClick()
            currentFavoriteEditId.value != null -> onFavoriteDiscardClick(currentFavoriteEditId.value.orEmpty())
        }

        _uiState.update { currentState ->
            currentState.copy(
                isBackDone = true,
            )
        }
    }

    internal fun onSearchFieldFocusChange(isFocused: Boolean) {
        isSearchFieldFocused.value = isFocused
        _uiState.update { previousState ->
            previousState.copy(
                isSearchFieldClearButtonVisible = isFocused,
                isBackDone = false,
            )
        }
    }

    internal fun onSearchFieldValueChange(text: String) {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                searchFieldText = text,
            )
        }
        latestQuery.value = text.trim()
    }

    internal fun onSearchFieldClearButtonClick() {
        latestQuery.value = ""

        _uiState.update { currentState ->
            currentState.copy(
                searchFieldText = "",
            )
        }

        viewModelScope.launch {
            _uiEventChannel.send(ClearFocus)
        }
    }

    internal fun onKeyboardVisibilityChanged(visible: Boolean) {
        if (!visible && latestQuery.value.isEmpty()) {
            onSearchFieldClearButtonClick()
        }
    }

    internal fun onSearchResultClick() {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                searchFieldText = "",
            )
        }
        clearResults()
    }

    internal fun onAddSearchResultToFavoriteClick(searchResultId: SearchResultId) {
        _uiState.update { currentState ->
            currentState.copy(
                searchResultList =
                    currentState.searchResultList.map { searchResultUiModel ->
                        if (searchResultUiModel is SearchResultUiModel.Result && searchResultUiModel.id == searchResultId) {
                            searchResultUiModel.copy(
                                isAddToFavoriteButtonVisible = false,
                            )
                        } else {
                            searchResultUiModel
                        }
                    },
            )
        }
        viewModelScope.launch {
            val searchResult = searchResultList.value?.find { it.id == searchResultId }

            searchResult?.let {
                addToFavoriteUseCase(
                    currentMobilityNetworkDetails.filterNotNull().first().id,
                    favoriteDestination = searchResult.asTripStepDestination(),
                )
            }
        }
    }

    internal fun onFavoriteEditClick(favoriteId: FavoriteId) {
        setEditingFavoriteIdUseCase(favoriteId = favoriteId)

        _uiState.update { previousState ->
            previousState.copy(
                isBackDone = false,
                favoritesList =
                    previousState.favoritesList.map { favoriteUiModel ->
                        val isFavoriteClick = favoriteUiModel.id == favoriteId
                        favoriteUiModel.copy(
                            isEditButtonVisible = !isFavoriteClick,
                            isEditButtonEnable = false,
                            isDeleteButtonVisible = !isFavoriteClick,
                            isDeleteButtonEnable = false,
                            isDragHandleVisible = false,
                            nameAlpha = if (isFavoriteClick) OPAQUE else TWENTY_FIVE_PERCENT,
                            isConfirmButtonVisible = isFavoriteClick,
                            isDiscardButtonVisible = isFavoriteClick,
                        )
                    },
            )
        }
    }

    internal fun onFavoriteDiscardClick(favoriteId: FavoriteId) {
        setEditingFavoriteIdUseCase(favoriteId = null)
        cancelFavoriteDeleteCountdown()
        _uiState.update { previousState ->
            previousState.copy(
                favoritesList =
                    previousState.favoritesList.map { favoriteUiModel ->
                        favoriteUiModel.copy(
                            name =
                                if (favoriteUiModel.id ==
                                    favoriteId
                                ) {
                                    favoriteList.value
                                        .find { favorite -> favorite.id == favoriteId }
                                        ?.displayName
                                        .orEmpty()
                                } else {
                                    favoriteUiModel.name
                                },
                        )
                    },
            )
        }
        reinitAllFavoriteEditUi()
    }

    internal fun onFavoriteConfirmClick() {
        setEditingFavoriteIdUseCase(favoriteId = null)
        reinitAllFavoriteEditUi()

        setPendingFavoriteChanges()
    }

    internal fun onFavoriteDeleteClick(favoriteId: FavoriteId) {
        setEditingFavoriteIdUseCase(favoriteId = favoriteId)

        cancelFavoriteDeleteCountdown()

        _uiState.update { previousState ->
            previousState.copy(
                favoritesList =
                    previousState.favoritesList.map { favorite ->
                        val isTargetFavorite = favorite.id == favoriteId

                        favorite.copy(
                            isDragHandleVisible = false,
                            isDeleteButtonEnable = false,
                            isEditButtonVisible = !isTargetFavorite,
                            isEditButtonEnable = false,
                            isDiscardButtonVisible = isTargetFavorite,
                            nameAlpha = if (isTargetFavorite) OPAQUE else TWENTY_FIVE_PERCENT,
                            isDeleteCountdownVisible = isTargetFavorite,
                            deleteCountdownProgressPercents = if (isTargetFavorite) 1f else 0f,
                        )
                    },
            )
        }

        startFavoriteDeleteCountdown(favoriteId = favoriteId)
    }

    internal fun onFavoriteNameChange(
        favoriteId: FavoriteId,
        newText: String,
    ) {
        _uiState.update { previousState ->
            previousState.copy(
                favoritesList =
                    previousState.favoritesList.map { favorite ->
                        favorite.copy(
                            name = if (favorite.id == favoriteId) newText else favorite.name,
                        )
                    },
            )
        }
    }

    internal fun onFavoriteListReorder(
        fromIndex: Int,
        toIndex: Int,
    ) {
        _uiState.update { previousState ->
            previousState.copy(
                favoritesList =
                    previousState.favoritesList.toMutableList().apply {
                        add(index = toIndex, element = removeAt(fromIndex))
                    },
            )
        }
        setPendingFavoriteChanges()
    }

    private fun observeFavoriteListEditMode() {
        isFavoriteListInEditModeUseCase()
            .onEach { isFavoriteListInEditMode ->
                _uiState.update { previousState ->
                    previousState.copy(
                        isFavoriteListInEditMode = isFavoriteListInEditMode,
                        favoritesList =
                            previousState.favoritesList
                                .map { favoriteUiModel ->
                                    favoriteUiModel.copy(
                                        isEditButtonVisible = true,
                                        isDeleteButtonVisible = true,
                                        isDragHandleVisible = true,
                                    )
                                },
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeFavoriteListPendingChanges() =
        hasPendingFavoriteChangesUseCase()
            .onEach { hasPendingFavoriteChanges ->
                if (!hasPendingFavoriteChanges) {
                    _uiState.update { previousUiState ->
                        previousUiState.copy(
                            favoritesList =
                                favoriteList.value.map { favorite ->
                                    favorite.toUiModel()
                                },
                        )
                    }
                }
            }.launchIn(viewModelScope)

    private fun observeFavoriteList() {
        favoriteList
            .map { favoriteList ->
                favoriteList.map { favorite ->
                    favorite.toUiModel()
                }
            }.onEach { favoriteUiModelList ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        favoritesList = favoriteUiModelList,
                    )
                }
            }.launchIn(viewModelScope)
    }

    private fun observeFavoriteListVisibilityConditions() =
        combine(
            favoriteList,
            isSearchFieldFocused,
        ) { favoriteList, isSearchFocused ->
            _uiState.update { prevState ->
                prevState.copy(
                    isFavoriteListVisible = favoriteList.isNotEmpty() && !isSearchFocused,
                )
            }
        }.launchIn(viewModelScope)

    private fun setPendingFavoriteChanges() =
        viewModelScope.launch {
            setPendingFavoriteChangesUseCase(
                favoriteList =
                    _uiState.value.favoritesList
                        .mapIndexedNotNull { index, favoriteUiModel ->
                            favoriteList.value
                                .find { favorite ->
                                    favorite.id == favoriteUiModel.id
                                }?.destination
                                ?.let { destination ->
                                    favoriteUiModel.toDomain(
                                        uiIndex = index,
                                        destination = destination,
                                    )
                                }
                        },
            )
        }

    private fun cancelFavoriteDeleteCountdown() {
        favoriteDeleteCountdownJob?.cancel()
        favoriteDeleteCountdownJob = null
    }

    private fun startFavoriteDeleteCountdown(favoriteId: FavoriteId) {
        favoriteDeleteCountdownJob =
            viewModelScope.launch {
                val startTime = TimeSource.Monotonic.markNow()
                val countdownDuration = COUNTDOWN_DURATION_MILLIS.milliseconds
                val frameDuration = FRAME_DURATION_MILLIS.milliseconds
                val totalFrames = (countdownDuration / frameDuration).toInt()
                var currentFrame = 0

                while (currentFrame <= totalFrames) {
                    val elapsed = startTime.elapsedNow()

                    // Calculate which frame we should be at based on elapsed time
                    val expectedFrame = (elapsed / frameDuration).toInt()

                    // Skip frames if we're behind schedule
                    currentFrame = maxOf(currentFrame, expectedFrame)

                    val progress = max(0f, 1f - (currentFrame.toFloat() / totalFrames.toFloat()))

                    _uiState.update { previousState ->
                        previousState.copy(
                            favoritesList =
                                previousState.favoritesList
                                    .map { favoriteUiModel ->
                                        favoriteUiModel.copy(
                                            deleteCountdownProgressPercents = if (favoriteUiModel.id == favoriteId) progress else 0f,
                                            nameAlpha =
                                                if (favoriteUiModel.id == favoriteId) {
                                                    (progress - 0.20f).coerceAtLeast(
                                                        minimumValue = 0f,
                                                    )
                                                } else {
                                                    TWENTY_FIVE_PERCENT
                                                },
                                        )
                                    },
                        )
                    }

                    if (progress <= 0f) {
                        _uiState.update { previousState ->
                            previousState.copy(
                                favoritesList =
                                    previousState.favoritesList.toMutableList().apply {
                                        removeAll { favoriteUiModel -> favoriteUiModel.id == favoriteId }
                                    },
                            )
                        }
                        setEditingFavoriteIdUseCase(favoriteId = null)
                        reinitAllFavoriteEditUi()
                        setPendingFavoriteChanges()
                        break
                    }

                    currentFrame++

                    // Calculate how long to delay to stay on schedule
                    val nextFrameTime = frameDuration * currentFrame
                    val delayDuration = maxOf(1.milliseconds, nextFrameTime - elapsed)

                    delay(delayDuration)
                }
            }
    }

    private fun clearResults() {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                isSearchProgressIndicatorVisible = false,
                searchResultList = emptyList(),
            )
        }
    }

    private fun reinitAllFavoriteEditUi() {
        _uiState.update { previousState ->
            previousState.copy(
                favoritesList =
                    previousState.favoritesList.map { favoriteUiModel ->
                        favoriteUiModel.copy(
                            nameAlpha = OPAQUE,
                            isEditButtonVisible = true,
                            isEditButtonEnable = true,
                            isDeleteButtonVisible = true,
                            isDeleteButtonEnable = true,
                            isDragHandleVisible = true,
                            isConfirmButtonVisible = false,
                            isDiscardButtonVisible = false,
                        )
                    },
            )
        }
    }

    private suspend fun executeSearch(query: String) {
        submitSearchQueryUseCase(
            mobilityNetworkDetails =
                currentMobilityNetworkDetails
                    .filterNotNull()
                    .first(),
            query = query,
        ).collect { searchState ->
            when (searchState) {
                Idle -> {
                    _uiState.update { previousState ->
                        previousState.copy(isSearchProgressIndicatorVisible = false)
                    }
                }
                Loading -> {
                    _uiState.update { previousState ->
                        previousState.copy(isSearchProgressIndicatorVisible = true)
                    }
                }
                is Success -> {
                    _uiState.update { previousState ->
                        previousState.copy(
                            isSearchProgressIndicatorVisible = searchState.isLoadingMore,
                            searchResultList =
                                searchState.resultList.toUiModels(
                                    currentMobilityNetworkId = currentMobilityNetworkDetails.filterNotNull().first().id,
                                    favoriteList = favoriteList.value,
                                ),
                        )
                    }
                }
                is SearchState.Error -> {
                    _uiState.update { previousUiState ->
                        previousUiState.copy(
                            isSearchProgressIndicatorVisible = false,
                            searchResultList =
                                listOf(
                                    SearchResultUiModel.Result(
                                        title = "${searchState.exception.message}",
                                        subtitle = "",
                                        id = "NO_ID",
                                    ),
                                ),
                        )
                    }
                }
            }
        }
    }
}

@KoverExclude
internal data class DestinationSheetUiState(
    val searchFieldText: String = "",
    val isSearchProgressIndicatorVisible: Boolean = false,
    val isSearchFieldClearButtonVisible: Boolean = false,
    val searchResultList: List<SearchResultUiModel> = emptyList(),
    val favoritesList: List<FavoriteUiModel> = emptyList(),
    val isFavoriteListVisible: Boolean = false,
    val isFavoriteListInEditMode: Boolean = false,
    val isBackDone: Boolean = true,
)

@KoverExclude
internal sealed class DestinationSheetUiEvent {
    object ClearFocus : DestinationSheetUiEvent()
}

internal fun List<SearchResult>.toUiModels(
    favoriteList: List<Favorite>,
    currentMobilityNetworkId: String,
): List<SearchResultUiModel> =
    map { result ->
        when (result) {
            is Station ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.name,
                    subtitle = "",
                    isAddToFavoriteButtonVisible =
                        addToFavoriteVisibility(
                            favoriteList = favoriteList,
                            result = result,
                            currentMobilityNetworkId = currentMobilityNetworkId,
                        ),
                )
            is Place ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.name,
                    subtitle = result.address?.toHouseNumberAndRoadDisplayString().orEmpty(),
                    isAddToFavoriteButtonVisible =
                        addToFavoriteVisibility(
                            favoriteList = favoriteList,
                            result = result,
                            currentMobilityNetworkId = currentMobilityNetworkId,
                        ),
                )

            is Address ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.address?.toCompleteDisplayString().orEmpty(),
                    subtitle = "",
                    isAddToFavoriteButtonVisible =
                        addToFavoriteVisibility(
                            favoriteList = favoriteList,
                            result = result,
                            currentMobilityNetworkId = currentMobilityNetworkId,
                        ),
                )
        }
    }

private fun addToFavoriteVisibility(
    favoriteList: List<Favorite>,
    result: SearchResult,
    currentMobilityNetworkId: String,
): Boolean =
    !favoriteList
        .map { it -> it.id }
        .contains(
            result.asTripStepDestination().generateFavoriteId(
                mobilityNetworkId = currentMobilityNetworkId,
            ),
        )

private fun Favorite.toUiModel() =
    FavoriteUiModel(
        id = id,
        name = displayName,
    )

private fun FavoriteUiModel.toDomain(
    uiIndex: Int,
    destination: TripStep.Destination,
) = Favorite(
    id = id,
    displayName = name,
    uiIndex = uiIndex,
    destination = destination,
)

private const val COUNTDOWN_DURATION_MILLIS = 3000L
private const val TARGET_FPS = 60
private const val FRAME_DURATION_MILLIS = 1000L / TARGET_FPS
