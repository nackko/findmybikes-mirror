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
import city.ludos.findmybikes.core.domain.LocationSearchException.NoQuery
import city.ludos.findmybikes.core.domain.LocationSearchException.NoResult
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.usecase.GetSearchResultFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SubmitSearchQueryUseCase
import city.ludos.findmybikes.core.location.domain.usecase.ThrottledSearchUseCaseInterface
import city.ludos.findmybikes.feature.destinationsheet.ui.SearchResultUiModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@OptIn(FlowPreview::class)
internal class DestinationSheetViewModel(
    private val getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val submitSearchQueryUseCase: SubmitSearchQueryUseCase,
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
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

    internal fun onSearchResultClick(searchResultId: String) {
        getSearchResultFlowUseCase().value.getOrNull()?.find { result -> result.id == searchResultId }?.let { result ->
            setTripDestinationUseCase(
                TripStep.Destination(
                    coordinates = result.coordinates,
                    name = result.name,
                    address = result.address,
                ),
            )
        }

        // set destinationstation
        _uiState.update { previousUiState ->
            previousUiState.copy(
                searchFieldText = "",
            )
        }
        clearResults()
    }

    private fun observeSearchResults() {
        getSearchResultFlowUseCase()
            .onEach { result ->
                result.fold(
                    onSuccess = { resultList ->
                        if (_uiState.value.searchFieldText.isNotEmpty()) {
                            _uiState.update { previousUiState ->
                                previousUiState.copy(
                                    searchResultList =
                                        resultList
                                            .map { domainResult ->
                                                with(domainResult) {
                                                    SearchResultUiModel.Result(
                                                        title = name.ifEmpty { address },
                                                        subtitle = if (name.isNotEmpty()) address else "",
                                                        id = id,
                                                    )
                                                }
                                            },
                                )
                            }
                        }
                    },
                    onFailure = { exception ->
                        when (exception) {
                            is NoQuery -> { /* no op */ }
                            is NoResult -> {
                                _uiState.update { previousUiState ->
                                    previousUiState.copy(
                                        searchResultList =
                                            listOf(
                                                SearchResultUiModel.NoResult,
                                            ),
                                    )
                                }
                            }
                            else -> {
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
                    },
                )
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
            submitSearchQueryUseCase(query)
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
        } finally {
            _uiState.update { it.copy(isSearchProgressIndicatorVisible = false) }
        }
    }
}

@KoverExclude
internal data class DestinationSheetUiState(
    val searchFieldText: String = "",
    val isSearchProgressIndicatorVisible: Boolean = false,
    val searchResultList: List<SearchResultUiModel> = emptyList(),
)
