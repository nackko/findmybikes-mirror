/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepositoryInterface {
    val tripOriginStationStepFlow: StateFlow<TripStep.OriginStationStep?>

    fun setTripOriginStation(originStationStep: TripStep.OriginStationStep?)

    val tripDestinationStationStepFlow: StateFlow<TripStep.DestinationStationStep?>

    fun setTripDestinationStation(destinationStationStep: TripStep.DestinationStationStep?)

    val tripDestinationFlow: Flow<TripStep.Destination?>

    fun setTripDestination(destination: TripStep.Destination?)

    val searchStateFlow: Flow<SearchState>

    fun submitSearchQuery(
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ): Flow<SearchState>

    val originFlow: SharedFlow<Result<TripStep.Origin>>
}
