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
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

class LocationRepository(
    userLocationDataSource: UserLocationDataSource,
    private val searchLocationDataSource: SearchLocationDataSource,
    private val userLocationResultMapper: (
        Result<Coordinates>,
    ) -> Result<TripStep.OriginUser> = { locationResult ->
        locationResult.fold(
            onSuccess = { userCoordinates ->
                Result.success(
                    value =
                        TripStep.OriginUser(
                            coordinates = userCoordinates,
                        ),
                )
            },
            onFailure = { exception ->
                Result.failure(
                    exception = exception,
                )
            },
        )
    },
    private val searchResultListMapper: (
        SearchResponseDto,
    ) -> List<SearchResult> = { responseDto ->
        responseDto.map { searchResultDto ->
            searchResultDto.toDomain()
        }
    },
    scope: CoroutineScope,
) : LocationRepositoryInterface {
    private val _tripOriginStationFlow =
        MutableStateFlow<OriginStation?>(null)

    override val tripOriginStationFlow: StateFlow<OriginStation?> = _tripOriginStationFlow

    override fun setTripOriginStation(originStation: OriginStation?) {
        _tripOriginStationFlow.value = originStation
    }

    private val _tripDestinationStationFlow =
        MutableStateFlow<TripStep.DestinationStation?>(null)

    override val tripDestinationStationFlow: StateFlow<TripStep.DestinationStation?> = _tripDestinationStationFlow

    override fun setTripDestinationStation(destinationStation: TripStep.DestinationStation?) {
        _tripDestinationStationFlow.value = destinationStation
    }

    private val _tripDestinationFlow =
        MutableStateFlow<TripStep.Destination?>(null)

    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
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

    private val _originUserFlow =
        userLocationDataSource
            .getLocationFlow()
            .map(transform = userLocationResultMapper)
            .shareIn(
                scope = scope,
                started = Eagerly,
                replay = 1,
            )

    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow
}
