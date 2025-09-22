/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.data.remote.osmnominatim.dto.toDomain
import city.ludos.findmybikes.framework.network.location.api.OsmNominatimApi

class OsmNominatimRemoteSearchLocationDataSource(
    private val api: OsmNominatimApi,
) : RemoteSearchLocationDataSource {
    override suspend fun submitSearchQuery(
        query: String,
        narrowingCircleCenter: Coordinates,
    ) = api.getSearchResult(query = query).fold(
        onSuccess = { searchResponse ->
            searchResponse.map { searchResult ->
                searchResult.toDomain()
            }
        },
        onFailure = { exception -> throw exception },
    )
}
