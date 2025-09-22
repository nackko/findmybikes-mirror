/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult

fun interface RemoteSearchLocationDataSource {
    suspend fun submitSearchQuery(
        query: String,
        narrowingCircleCenter: Coordinates,
    ): List<SearchResult>
}
