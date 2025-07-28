/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.domain.entity.TripOrigin
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepositoryInterface {
    val tripOriginFlow: StateFlow<TripOrigin?>

    fun setTripOrigin(tripOrigin: TripOrigin?)

    val searchResultFlow: StateFlow<Result<List<SearchResult>>>

    suspend fun submitSearchQuery(query: String)

    val userLocationFlow: SharedFlow<Result<Coordinates>>
}
