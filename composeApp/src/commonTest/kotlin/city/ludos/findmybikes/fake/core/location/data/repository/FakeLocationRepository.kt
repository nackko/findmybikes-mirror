/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.repository

import city.ludos.findmybikes.core.domain.LocationSearchException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Fake LocationRepository with fully configurable user‑location, trip‑origin, and search behavior.
 */
internal class FakeEmptyLocationRepository(
    // trip‑origin
    initialTripOrigin: TripStep.OriginStation? = null,
    // initial value for searchResultFlow
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    // stub to run when submitSearchQuery(...) is called
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location = empty SharedFlow
    private val _originUserFlow = MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1)
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _originStationFlow = MutableStateFlow(initialTripOrigin)
    override val originStationFlow: StateFlow<TripStep.OriginStation?> = _originStationFlow

    override fun setOriginStation(originStation: TripStep.OriginStation?) {
        _originStationFlow.value = originStation
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        _searchResultFlow.value = searchStub(query)
    }
}

/**
 * Fake LocationRepository that starts with one coordinate (or any failure you choose),
 * supports trip‑origin, and has configurable search behavior.
 */
internal open class FakeSuccessLocationRepository(
    private val coordinatesResult: Result<Coordinates> =
        Result.success(
            Coordinates(latitude = 45.53543, longitude = -73.5822),
        ),
    initialTripOrigin: TripStep.OriginStation? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location
    private val _originUserFlow =
        MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1).apply {
            tryEmit(Result.success(TripStep.OriginUser(coordinates = coordinatesResult.getOrNull()!!)))
        }
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _originStationFlow = MutableStateFlow(initialTripOrigin)
    override val originStationFlow: StateFlow<TripStep.OriginStation?> = _originStationFlow

    override fun setOriginStation(originStation: TripStep.OriginStation?) {
        _originStationFlow.value = originStation
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        _searchResultFlow.value = searchStub(query)
    }
}

/**
 * Fake LocationRepository that starts with one failure for user‑location,
 * supports trip‑origin, and has configurable search behavior.
 */
internal class FakeFailureLocationRepository(
    private val locationException: Exception,
    initialTripOrigin: TripStep.OriginStation? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location
    private val _originUserFlow =
        MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1).apply {
            tryEmit(Result.failure(locationException))
        }
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _originStationFlow = MutableStateFlow(initialTripOrigin)
    override val originStationFlow: StateFlow<TripStep.OriginStation?> = _originStationFlow

    override fun setOriginStation(originStation: TripStep.OriginStation?) {
        _originStationFlow.value = originStation
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        _searchResultFlow.value = searchStub(query)
    }
}
