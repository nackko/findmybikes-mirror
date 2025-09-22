/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.data.remote.here.autosuggest.dto.toDomain
import city.ludos.findmybikes.framework.network.location.api.HereApi
import city.ludos.findmybikes.languageTagBcp47

class HereRemoteSearchLocationDataSource(
    private val api: HereApi,
) : RemoteSearchLocationDataSource {
    override suspend fun submitSearchQuery(
        query: String,
        narrowingCircleCenter: Coordinates,
    ): List<SearchResult> =
        api
            .getSuggestionList(
                query = query,
                inCircleString = narrowingCircleCenter.toHereInCircleString(),
                languageBcp47 = languageTagBcp47,
            ).fold(
                onSuccess = { autosuggestResponse ->
                    autosuggestResponse.items
                        .map { autosuggestResultDto -> autosuggestResultDto.toDomain() }
                },
                onFailure = { exception -> throw exception },
            )
}

private fun Coordinates.toHereInCircleString(): String = "circle:$latitude,$longitude;r=$CIRCLE_RADIUS_METERS"

private const val CIRCLE_RADIUS_METERS = 30_000
