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
import city.ludos.findmybikes.core.favorite.domain.usecase.IsFavoriteDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.usecase.GetTripDestinationFlowUseCase
import city.ludos.findmybikes.core.location.domain.usecase.GetTripFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.OpenNavigationAppUseCase
import city.ludos.findmybikes.feature.triprecap.ui.TripUiModel
import city.ludos.findmybikes.feature.triprecap.ui.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
internal class TripRecapViewModel(
    getTripFlowUseCase: GetTripFlowUseCase,
    private val openNavigationAppUseCase: OpenNavigationAppUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
    private val isFavoriteDestinationFlowUseCase: IsFavoriteDestinationFlowUseCase,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(
            value =
                TripRecapUiState(
                    tripRecap = TripUiModel(),
                ),
        )
    val uiState: StateFlow<TripRecapUiState> = _uiState.asStateFlow()

    private val tripFlow: StateFlow<Trip?> =
        getTripFlowUseCase()
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        observeIsFavoriteDestination()
    }

    internal fun onFirstLegDirectionsClick() {
        (tripFlow.value?.firstLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    internal fun onTripSecondLegDirectionsClick() {
        (tripFlow.value?.secondLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    internal fun onTripThirdLegDirectionsClick() {
        (tripFlow.value?.thirdLeg as? TripLeg.Defined)?.let { leg ->
            openNavigationAppUseCase(
                tripLeg = leg,
            )
        }
    }

    private fun observeIsFavoriteDestination() {
        combine(
            tripFlow.filterNotNull(),
            getTripDestinationUseCase().filterNotNull(),
            getCurrentMobilityNetworkDetailsFlowUseCase().filterNotNull(),
        ) { trip, destination, details ->
            Triple(trip, destination, details)
        }.flatMapLatest { (trip, destination, details) ->
            isFavoriteDestinationFlowUseCase(
                mobilityNetworkId = details.id,
                destination = destination,
            ).map { isFavorite ->
                Pair(trip, isFavorite)
            }
        }.onEach { (trip, isFavorite) ->
            _uiState.update { previousUiState ->
                previousUiState.copy(
                    tripRecap = trip.toUiModel(isDestinationFavorite = isFavorite),
                )
            }
        }.launchIn(viewModelScope)
    }
}

@KoverExclude
internal data class TripRecapUiState(
    val tripRecap: TripUiModel,
)
