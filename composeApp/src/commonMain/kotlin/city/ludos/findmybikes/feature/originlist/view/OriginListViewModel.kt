/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.view

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.mobility.domain.usecase.GetLocationFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.feature.originlist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.originlist.ui.StationUiModel
import city.ludos.findmybikes.feature.originlist.ui.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Lazily
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.ranges.contains
import kotlin.time.Duration

internal class OriginListViewModel(
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getLocationFlowUseCase: GetLocationFlowUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = OriginListUiState())
    val uiState: StateFlow<OriginListUiState> = _uiState.asStateFlow()

    private val refreshMobilityNetworkStatusTrigger = MutableSharedFlow<Unit>(replay = 1)

    init {
        combineStationListWithUserCoordinates()
    }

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
        viewModelScope.launch {
            getMobilityNetworkStatusFlowUseCase.refresh()
            val result = getMobilityNetworkStatusFlowUseCase().value
            _uiState.update { prev ->
                prev.copy(
                    isRefreshing = false,
                    isErrorMessageVisible = result.isFailure,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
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
                        onFailure = { _ ->
                            null
                        },
                    )
                }.filterNotNull()
                .shareIn(
                    scope = viewModelScope,
                    started = Lazily,
                    replay = 1,
                )

        getMobilityNetworkStatusFlowUseCase()
            .onStart {
                _uiState.update { it.copy(isProgressIndicatorVisible = true) }
            }.onEach { result ->
                result.exceptionOrNull()?.let { error ->
                    _uiState.update {
                        it.copy(
                            isProgressIndicatorVisible = false,
                            isRefreshing = false,
                            isErrorMessageVisible = true,
                            errorMessage = error.message,
                        )
                    }
                }
            }.mapNotNull { it.getOrNull()?.stationList }
            .combine(locationFlow) { stationList, loc ->
                stationList
                    .sortedBy { it.coordinates.distanceTo(loc).meters }
                    .map { it.toUiModel(userCoordinates = loc) }
            }.onEach { list ->
                _uiState.update {
                    it.copy(
                        isProgressIndicatorVisible = false,
                        isRefreshing = false,
                        mobilityNetworkStationList = list,
                        selectedStationId = it.selectedStationId ?: list.firstOrNull()?.id,
                    )
                }
            }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class OriginListUiState(
    val isProgressIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val isErrorMessageVisible: Boolean = false,
    val isNaughtyButtonVisible: Boolean = false,
    val errorMessage: String? = null,
    val selectedStationId: String? = null,
    val selectedRowBackground: Color = Transparent,
    val mobilityNetworkStationList: List<StationUiModel> = emptyList(),
)

internal fun Duration.toDisplayString(): String =
    when (inWholeMinutes) {
        in 0..59 -> "~${inWholeMinutes}min"
        else -> "> 1h"
    }
