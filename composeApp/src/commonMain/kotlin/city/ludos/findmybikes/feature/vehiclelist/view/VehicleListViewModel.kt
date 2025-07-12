/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class VehicleListViewModel(
    private val getMobilityNetworkStatusUseCase: GetMobilityNetworkStatusUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(value = VehicleListUiState())
    val uiState: StateFlow<VehicleListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getMobilityNetworkStatusUseCase()
                .fold(
                    onSuccess = { mobilityNetworkStatus ->
                        _uiState.update { uiState ->
                            uiState.copy(
                                isProgressIndicatorVisible = false,
                                mobilityNetworkStatusRawString = mobilityNetworkStatus.toString(),
                            )
                        }
                    },
                    onFailure = { exception ->
                        _uiState.update { uiState ->
                            uiState.copy(
                                isProgressIndicatorVisible = false,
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
    val isErrorMessageVisible: Boolean = false,
    val errorMessage: String? = null,
    val mobilityNetworkStatusRawString: String? = null,
)
