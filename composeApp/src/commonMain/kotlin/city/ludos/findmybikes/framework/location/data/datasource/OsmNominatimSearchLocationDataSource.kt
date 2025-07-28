/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.location.data.datasource

import city.ludos.findmybikes.core.location.data.datasource.SearchLocationDataSource
import city.ludos.findmybikes.framework.location.data.api.OsmNominatimApi

class OsmNominatimSearchLocationDataSource(
    private val api: OsmNominatimApi,
) : SearchLocationDataSource {
    override suspend fun submitSearchQuery(query: String) = api.getSearchResult(query = query)
}
