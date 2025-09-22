/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class SubmitSearchQueryUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(
        mobilityNetworkDetails: MobilityNetworkDetails,
        query: String,
    ): Flow<SearchState> =
        query.trim().let { trimmedQuery ->
            if (trimmedQuery.length < QUERY_LENGTH_MIN) {
                flowOf(SearchState.Idle)
            } else {
                repository.submitSearchQuery(
                    mobilityNetworkId = mobilityNetworkDetails.id,
                    mobilityNetworkCoordinates = mobilityNetworkDetails.location,
                    query = trimmedQuery,
                )
            }
        }
}

private const val QUERY_LENGTH_MIN = 3
