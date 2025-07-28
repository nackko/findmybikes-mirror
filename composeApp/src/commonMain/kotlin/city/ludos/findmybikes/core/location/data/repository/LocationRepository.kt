/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.data.datasource.SearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.core.location.data.datasource.dto.toDomain
import city.ludos.findmybikes.core.location.domain.entity.TripOrigin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.shareIn

class LocationRepository(
    userLocationDataSource: UserLocationDataSource,
    private val searchLocationDataSource: SearchLocationDataSource,
    private val searchResultListMapper: (
        SearchResponseDto,
    ) -> List<SearchResult> = { responseDto ->
        responseDto.map { searchResultDto ->
            searchResultDto.toDomain()
        }
    },
    scope: CoroutineScope,
) : LocationRepositoryInterface {
    private val _tripOriginFlow =
        MutableStateFlow<TripOrigin?>(null)

    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }

    private val _searchResultFlow =
        MutableStateFlow<Result<List<SearchResult>>>(
            Result.failure(LocationSearchException.NoQuery),
        )

    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        val domainResult: Result<List<SearchResult>> =
            runCatching {
                val response =
                    searchLocationDataSource.submitSearchQuery(query = query).fold(
                        onSuccess = { result ->
                            result.ifEmpty {
                                throw LocationSearchException.NoResult
                            }
                        },
                        onFailure = { exception -> throw exception },
                    )
                searchResultListMapper(response)
            }
        _searchResultFlow.value = domainResult
    }

    private val _userLocationFlow =
        userLocationDataSource
            .getLocationFlow()
            .shareIn(
                scope = scope,
                started = Eagerly,
                replay = 1,
            )

    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow
}
