/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.OpenNavigationAppUseCase
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import city.ludos.findmybikes.feature.triprecap.ui.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

internal class TripRecapViewModel(
    private val getTripFlowUseCase: GetTripFlowUseCase,
    private val openNavigationAppUseCase: OpenNavigationAppUseCase,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            value =
                TripRecapUiState(
                    tripRecap = TripUiModel(),
                ),
        )
    val uiState: StateFlow<TripRecapUiState> = _uiState.asStateFlow()

    init {
        observeTrip()
    }

    internal fun onFirstLegDirectionsClick() {
        (getTripFlowUseCase().value.firstLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    internal fun onTripSecondLegDirectionsClick() {
        (getTripFlowUseCase().value.secondLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    internal fun onTripThirdLegDirectionsClick() {
        (getTripFlowUseCase().value.thirdLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    private fun observeTrip() {
        getTripFlowUseCase()
            .onEach { trip ->
                _uiState.update { previousUiState ->
                    previousUiState.copy(
                        tripRecap = trip.toUiModel(),
                    )
                }
            }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class TripRecapUiState(
    val tripRecap: TripUiModel,
)
