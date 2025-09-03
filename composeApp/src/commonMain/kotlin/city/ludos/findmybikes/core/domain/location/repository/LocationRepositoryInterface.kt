/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.repository

import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepositoryInterface {
    val tripOriginStationFlow: StateFlow<TripStep.OriginStation?>

    fun setTripOriginStation(originStation: TripStep.OriginStation?)

    val tripDestinationStationFlow: StateFlow<TripStep.DestinationStation?>

    fun setTripDestinationStation(destinationStation: TripStep.DestinationStation?)

    val tripDestinationFlow: StateFlow<TripStep.Destination?>

    fun setTripDestination(destination: TripStep.Destination?)

    val searchResultListFlow: StateFlow<SearchResultList?>

    suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    )

    val originUserFlow: SharedFlow<Result<TripStep.OriginUser>>
}
