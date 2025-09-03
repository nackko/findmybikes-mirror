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
import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Address
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Place
import city.ludos.findmybikes.core.domain.location.entity.SearchResult.Station
import city.ludos.findmybikes.core.domain.location.entity.toCompleteString
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadString
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Idle
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Loading
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase.SearchState.Success
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.Error
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel.NoResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@OptIn(FlowPreview::class)
internal class DestinationSheetViewModel(
    private val getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val submitSearchQueryUseCase: SubmitSearchQueryUseCase,
    private val getCurrentMobilityNetworkDetailsUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    throttledSearchUseCase: ThrottledSearchUseCaseInterface,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = DestinationSheetUiState())
    val uiState: StateFlow<DestinationSheetUiState> = _uiState.asStateFlow()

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
    }

    internal fun onSearchFieldValueChange(text: String) {
        _uiState.update { previousUiState ->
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

    private fun clearResults() {
        _uiState.update { previousUiState ->
            previousUiState.copy(
                isSearchProgressIndicatorVisible = false,
                searchResultList = emptyList(),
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
)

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
                    subtitle = result.address!!.toHouseNumberAndRoadString(),
                )

            is Address ->
                SearchResultUiModel.Result(
                    id = result.id,
                    title = result.address!!.toCompleteString(),
                    subtitle = "",
                )
        }
    }
