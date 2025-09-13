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
import city.ludos.findmybikes.core.appstate.domain.usecase.IsFavoriteListInEditModeUseCase
import city.ludos.findmybikes.core.appstate.domain.usecase.SetEditingFavoriteIdUseCase
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Alpha.TWENTY_FIVE_PERCENT
import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Address
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Place
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Station
import city.ludos.findmybikes.core.domain.location.entity.toCompleteDisplayString
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadDisplayString
import city.ludos.findmybikes.core.favorite.domain.usecase.GetFavoriteListFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Success
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.feature.destinationsheet.ui.FavoriteUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.Error
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.NoResult
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
internal class DestinationSheetViewModel(
    private val getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val submitSearchQueryUseCase: SubmitSearchQueryUseCase,
    private val getCurrentMobilityNetworkDetailsUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val getFavoriteListFlowUseCase: GetFavoriteListFlowUseCase,
    throttledSearchUseCase: ThrottledSearchUseCaseInterface,
    private val isFavoriteListInEditModeUseCase: IsFavoriteListInEditModeUseCase,
    private val setEditingFavoriteIdUseCase: SetEditingFavoriteIdUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = DestinationSheetUiState())
    val uiState: StateFlow<DestinationSheetUiState> = _uiState.asStateFlow()

    private val _uiEventChannel = Channel<DestinationSheetUiEvent>(capacity = BUFFERED)
    val uiEventChannel: Flow<DestinationSheetUiEvent> = _uiEventChannel.receiveAsFlow()

    private val latestQuery = MutableStateFlow("")

    init {
        latestQuery
            .filter { query -> query.isBlank() }
            .onEach { clearResults() }
            .launchIn(viewModelScope)

        throttledSearchUseCase(latestQuery)
            .onEach { query -> executeSearch(query) }
            .launchIn(viewModelScope)

        observeSearchResults()
        observeFavoriteList()
        observeFavoriteListEditMode()
    }

    internal fun onSearchFieldValueChange(text: String) {
        _uiState.update { previousUiState ->
            if (previousUiState.searchFieldText.isNotEmpty() && text.isEmpty()) {
                viewModelScope.launch {
                    _uiEventChannel.send(DestinationSheetUiEvent.ClearFocus)
                }
            }

            previousUiState.copy(
                searchFieldText = text,
            )
        }
        latestQuery.value = text.trim()
    }

    internal fun onSearchResultClick() {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                searchFieldText = "",
            )
        }
        clearResults()
    }

    internal fun onFavoriteEditClick(favoriteId: FavoriteId) {
        setEditingFavoriteIdUseCase(favoriteId = favoriteId)

        _uiState.update { previousState ->
            previousState.copy(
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

    internal fun onFavoriteDiscardClick() {
        setEditingFavoriteIdUseCase(favoriteId = null)

        reinitAllFavoriteEditUi()
    }

    internal fun onFavoriteConfirmClick() {
        setEditingFavoriteIdUseCase(favoriteId = null)

        reinitAllFavoriteEditUi()
    }

    internal fun onFavoriteDeleteClick(favoriteId: FavoriteId) {}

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
    }

    private fun observeSearchResults() {
        getSearchResultFlowUseCase()
            .map { domainSearchState ->
                when (domainSearchState) {
                    is SearchState.Error -> {
                        when (domainSearchState.exception) {
                            is LocationSearchException.NoResult -> {
                                _uiState.update { currentUiState ->
                                    currentUiState.copy(
                                        isSearchProgressIndicatorVisible = false,
                                        searchResultList = listOf(NoResult),
                                    )
                                }
                            }
                            else -> {
                                // todo FMB-127 -- error management and user feedback
                                _uiState.update { currentUiState ->
                                    currentUiState.copy(
                                        isSearchProgressIndicatorVisible = false,
                                        searchResultList =
                                            listOf(
                                                Error(title = domainSearchState.exception.message.orEmpty()),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                    Idle -> {
                        _uiState.update { currentUiState ->
                            currentUiState.copy(
                                isSearchProgressIndicatorVisible = false,
                                searchResultList = emptyList(),
                            )
                        }
                    }
                    Loading -> {
                        _uiState.update { currentUiState ->
                            currentUiState.copy(
                                isSearchProgressIndicatorVisible = true,
                            )
                        }
                    }
                    is Success -> {
                        _uiState.update { currentUiState ->
                            currentUiState.copy(
                                searchResultList = domainSearchState.resultList.toUiModels(),
                                isSearchProgressIndicatorVisible = domainSearchState.isLoadingMore,
                            )
                        }
                    }
                }
            }.launchIn(viewModelScope)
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

    private fun observeFavoriteList() {
        getCurrentMobilityNetworkDetailsUseCase()
            .filterNotNull()
            .flatMapLatest { mobilityNetworkDetails ->
                getFavoriteListFlowUseCase(mobilityNetworkId = mobilityNetworkDetails.id)
            }.map { favoriteList ->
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
        try {
            _uiState.update { it.copy(isSearchProgressIndicatorVisible = true) }
            submitSearchQueryUseCase(
                mobilityNetworkId = getCurrentMobilityNetworkDetailsUseCase().value?.id,
                query = query,
            )
        } catch (exception: Exception) {
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    isSearchProgressIndicatorVisible = false,
                    searchResultList =
                        listOf(
                            SearchResultUiModel.Result(
                                title = "${exception.message}",
                                subtitle = "",
                                id = "NO_ID",
                            ),
                        ),
                )
            }
        }
    }
}

@KoverExclude
internal data class DestinationSheetUiState(
    val searchFieldText: String = "",
    val isSearchProgressIndicatorVisible: Boolean = false,
    val searchResultList: List<SearchResultUiModel> = emptyList(),
    val favoritesList: List<FavoriteUiModel> = emptyList(),
    val isFavoriteListInEditMode: Boolean = false,
)

@KoverExclude
internal sealed class DestinationSheetUiEvent {
    object ClearFocus : DestinationSheetUiEvent()
}

internal fun List<SearchResult>.toUiModels(): List<SearchResultUiModel> =
    map { result ->
        when (result) {
            is Station ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.name,
                    subtitle = "",
                )
            is Place ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.name,
                    subtitle = result.address?.toHouseNumberAndRoadDisplayString().orEmpty(),
                )

            is Address ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.address?.toCompleteDisplayString().orEmpty(),
                    subtitle = "",
                )
        }
    }

private fun Favorite.toUiModel() =
    FavoriteUiModel(
        id = id,
        name = displayName,
    )
