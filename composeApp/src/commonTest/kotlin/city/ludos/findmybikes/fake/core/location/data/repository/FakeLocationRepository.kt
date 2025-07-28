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
import city.ludos.findmybikes.core.location.domain.entity.TripOrigin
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
    initialTripOrigin: TripOrigin? = null,
    // initial value for searchResultFlow
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    // stub to run when submitSearchQuery(...) is called
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location = empty SharedFlow
    private val _userLocationFlow = MutableSharedFlow<Result<Coordinates>>(replay = 1)
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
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
    initialTripOrigin: TripOrigin? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location
    private val _userLocationFlow =
        MutableSharedFlow<Result<Coordinates>>(replay = 1).apply {
            tryEmit(coordinatesResult)
        }
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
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
    initialTripOrigin: TripOrigin? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
) : LocationRepositoryInterface {
    // user‑location
    private val _userLocationFlow =
        MutableSharedFlow<Result<Coordinates>>(replay = 1).apply {
            tryEmit(Result.failure(locationException))
        }
    override val userLocationFlow: SharedFlow<Result<Coordinates>> = _userLocationFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        _searchResultFlow.value = searchStub(query)
    }
}
