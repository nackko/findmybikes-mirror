/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.repository

import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepositoryInterface {
    val originStationFlow: StateFlow<TripStep.OriginStation?>

    fun setOriginStation(originStation: TripStep.OriginStation?)

    val searchResultFlow: StateFlow<Result<List<SearchResult>>>

    suspend fun submitSearchQuery(query: String)

    val originUserFlow: SharedFlow<Result<TripStep.OriginUser>>
}
