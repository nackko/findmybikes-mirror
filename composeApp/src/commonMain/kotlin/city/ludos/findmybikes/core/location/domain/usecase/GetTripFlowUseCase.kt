/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GetTripFlowUseCase(
    private val getUserOriginFlowUseCase: GetUserOriginFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val getTripDestinationStationFlowUseCase: GetTripDestinationStationFlowUseCase,
    private val getTripDestinationFlowUseCase: GetTripDestinationFlowUseCase,
    scope: CoroutineScope,
) {
    private val tripFlow by lazy {
        combine(
            getUserOriginFlowUseCase(),
            getTripOriginStationFlowUseCase(),
            getTripDestinationStationFlowUseCase(),
            getTripDestinationFlowUseCase(),
        ) { userOriginResult, originStation, destinationStation, destination ->

            val userOrigin = userOriginResult.getOrNull() ?: return@combine Trip()

            val isMultileg = originStation != null && destinationStation != null

            Trip(
                firstLeg =
                    when {
                        isMultileg -> {
                            TripLeg.Defined(depart = userOrigin, arrival = originStation)
                        }
                        destination != null -> {
                            TripLeg.Defined(depart = userOrigin, arrival = destination)
                        }
                        originStation != null -> {
                            TripLeg.Defined(depart = userOrigin, arrival = originStation)
                        }
                        else -> TripLeg.Undefined
                    },
                secondLeg =
                    if (isMultileg) {
                        TripLeg.Defined(depart = originStation, arrival = destinationStation)
                    } else {
                        TripLeg.Undefined
                    },
                thirdLeg =
                    if (destinationStation != null && destination != null) {
                        TripLeg.Defined(depart = destinationStation, arrival = destination)
                    } else {
                        TripLeg.Undefined
                    },
            )
        }.stateIn(
            scope = scope,
            started = WhileSubscribed(stopTimeoutMillis = FLOW_TIMEOUT_COLLECTION_MILLIS),
            initialValue = Trip(),
        )
    }

    operator fun invoke(): StateFlow<Trip> = tripFlow
}

private const val FLOW_TIMEOUT_COLLECTION_MILLIS = 5000L
