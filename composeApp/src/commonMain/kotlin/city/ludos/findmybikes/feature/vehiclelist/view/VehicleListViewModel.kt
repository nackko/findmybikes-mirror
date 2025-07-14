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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.GetRowStylingUseCase
import city.ludos.findmybikes.feature.vehiclelist.ui.StationUiModel
import city.ludos.findmybikes.feature.vehiclelist.ui.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class VehicleListViewModel(
    private val getMobilityNetworkStatusUseCase: GetMobilityNetworkStatusUseCase,
    private val getRowStylingUseCase: GetRowStylingUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = VehicleListUiState())
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    init {
        loadMobilityNetworkAvailabilityData()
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

    internal fun onRowClick(stationId: String) {
        _uiState.update { uiState ->
            uiState.copy(
                selectedStationId = stationId,
            )
        }
    }

    internal fun onPullToRefresh() {
        _uiState.update { uiState ->
            uiState.copy(
                isRefreshing = true,
            )
        }
        loadMobilityNetworkAvailabilityData()
    }

    private fun loadMobilityNetworkAvailabilityData() {
        viewModelScope.launch {
            getMobilityNetworkStatusUseCase()
                .fold(
                    onSuccess = { mobilityNetworkStatus ->
                        _uiState.update { uiState ->
                            uiState.copy(
                                isProgressIndicatorVisible = false,
                                isRefreshing = false,
                                mobilityNetworkStationList =
                                    mobilityNetworkStatus.stationList.map { station ->
                                        station.toUiModel()
                                    },
                                selectedStationId = uiState.selectedStationId ?: mobilityNetworkStatus.stationList.firstOrNull()?.id,
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update { uiState ->
                            uiState.copy(
                                isProgressIndicatorVisible = false,
                                isRefreshing = false,
                                isErrorMessageVisible = true,
                                errorMessage = "${exception.message}",
                            )
                        }
                    },
                )
        }
    }
}

@KoverExclude
internal data class VehicleListUiState(
    val isProgressIndicatorVisible: Boolean = true,
    val isRefreshing: Boolean = false,
    val isErrorMessageVisible: Boolean = false,
    val errorMessage: String? = null,
    val selectedStationId: String? = null,
    val selectedRowBackground: Color = Transparent,
    val mobilityNetworkStationList: List<StationUiModel> = emptyList(),
)
