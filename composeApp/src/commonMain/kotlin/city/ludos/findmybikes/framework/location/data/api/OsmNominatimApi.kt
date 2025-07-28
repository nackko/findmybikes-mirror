/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.location.data.api

import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.framework.mobility.data.api.NominatimSearchResource
import city.ludos.findmybikes.framework.network.executeToResult
import io.ktor.client.HttpClient

class OsmNominatimApi(
    private val httpClient: HttpClient,
) {
    suspend fun getSearchResult(query: String): Result<SearchResponseDto> =
        httpClient.executeToResult(resource = NominatimSearchResource(q = query))
}
