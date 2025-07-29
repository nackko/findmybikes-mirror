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
 * Fake LocationRepository with fully configurable flows, search behavior, and test hooks.
 */
internal class FakeEmptyLocationRepository(
    // trip‑origin
    initialTripOrigin: TripStep.OriginStation? = null,
    // initial destinationStation
    initialDestinationStation: TripStep.DestinationStation? = null,
    // initial destination
    initialDestination: TripStep.Destination? = null,
    // initial value for searchResultFlow
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    // stub to produce a result when submitSearchQuery(...) is called
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
    // optional callback invoked on each submitSearchQuery
    private val onSubmit: suspend (String) -> Unit = {},
) : LocationRepositoryInterface {
    // user‑location = empty SharedFlow
    private val _originUserFlow = MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1)
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginStationFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationFlow: StateFlow<TripStep.OriginStation?> = _tripOriginStationFlow

    override fun setTripOriginStation(originStation: TripStep.OriginStation?) {
        _tripOriginStationFlow.value = originStation
    }

    // destinationStation
    private val _tripDestinationStationFlow = MutableStateFlow(initialDestinationStation)
    override val tripDestinationStationFlow: StateFlow<TripStep.DestinationStation?> = _tripDestinationStationFlow

    override fun setTripDestinationStation(destinationStation: TripStep.DestinationStation?) {
        _tripDestinationStationFlow.value = destinationStation
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        onSubmit(query)
        _searchResultFlow.value = searchStub(query)
    }

    /**
     * Test helper: manually push a new search result into the flow.
     */
    fun updateSearchResults(result: Result<List<SearchResult>>) {
        _searchResultFlow.value = result
    }
}

/**
 * Fake LocationRepository that emits one successful user-location, supports trip‑origin, destination,
 * and has configurable search behavior and test hooks.
 */
internal open class FakeSuccessLocationRepository(
    private val coordinatesResult: Result<Coordinates> =
        Result.success(
            Coordinates(latitude = 45.53543, longitude = -73.5822),
        ),
    initialTripOrigin: TripStep.OriginStation? = null,
    initialDestinationStation: TripStep.DestinationStation? = null,
    initialDestination: TripStep.Destination? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
    private val onSubmit: suspend (String) -> Unit = {},
) : LocationRepositoryInterface {
    // user‑location
    private val _originUserFlow =
        MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1).apply {
            tryEmit(Result.success(TripStep.OriginUser(coordinates = coordinatesResult.getOrNull()!!)))
        }
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginStationFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationFlow: StateFlow<TripStep.OriginStation?> = _tripOriginStationFlow

    override fun setTripOriginStation(originStation: TripStep.OriginStation?) {
        _tripOriginStationFlow.value = originStation
    }

    // destinationStation
    private val _tripDestinationStationFlow = MutableStateFlow(initialDestinationStation)
    override val tripDestinationStationFlow: StateFlow<TripStep.DestinationStation?> = _tripDestinationStationFlow

    override fun setTripDestinationStation(destinationStation: TripStep.DestinationStation?) {
        _tripDestinationStationFlow.value = destinationStation
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        onSubmit(query)
        _searchResultFlow.value = searchStub(query)
    }

    /**
     * Test helper: manually push a new search result into the flow.
     */
    fun updateSearchResults(result: Result<List<SearchResult>>) {
        _searchResultFlow.value = result
    }
}

/**
 * Fake LocationRepository that emits one failure for user‑location, supports trip‑origin, destination,
 * and has configurable search behavior and test hooks.
 */
internal class FakeFailureLocationRepository(
    private val locationException: Exception,
    initialTripOrigin: TripStep.OriginStation? = null,
    initialDestinationStation: TripStep.DestinationStation? = null,
    initialDestination: TripStep.Destination? = null,
    initialSearchResult: Result<List<SearchResult>> =
        Result.failure(LocationSearchException.NoQuery),
    private val searchStub: suspend (String) -> Result<List<SearchResult>> =
        { initialSearchResult },
    private val onSubmit: suspend (String) -> Unit = {},
) : LocationRepositoryInterface {
    // user‑location
    private val _originUserFlow =
        MutableSharedFlow<Result<TripStep.OriginUser>>(replay = 1).apply {
            tryEmit(Result.failure(locationException))
        }
    override val originUserFlow: SharedFlow<Result<TripStep.OriginUser>> = _originUserFlow.asSharedFlow()

    // trip‑origin
    private val _tripOriginStationFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationFlow: StateFlow<TripStep.OriginStation?> = _tripOriginStationFlow

    override fun setTripOriginStation(originStation: TripStep.OriginStation?) {
        _tripOriginStationFlow.value = originStation
    }

    // destinationStation
    private val _tripDestinationStationFlow = MutableStateFlow(initialDestinationStation)
    override val tripDestinationStationFlow: StateFlow<TripStep.DestinationStation?> = _tripDestinationStationFlow

    override fun setTripDestinationStation(destinationStation: TripStep.DestinationStation?) {
        _tripDestinationStationFlow.value = destinationStation
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search‑results
    private val _searchResultFlow = MutableStateFlow(initialSearchResult)
    override val searchResultFlow: StateFlow<Result<List<SearchResult>>> = _searchResultFlow

    override suspend fun submitSearchQuery(query: String) {
        onSubmit(query)
        _searchResultFlow.value = searchStub(query)
    }

    /**
     * Test helper: manually push a new search result into the flow.
     */
    fun updateSearchResults(result: Result<List<SearchResult>>) {
        _searchResultFlow.value = result
    }
}
