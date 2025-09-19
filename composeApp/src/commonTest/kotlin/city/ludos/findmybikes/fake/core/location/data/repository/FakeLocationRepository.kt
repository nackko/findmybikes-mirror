/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

// -----------------------------
// Shared helper (internal only)
// -----------------------------
private class SearchQueue {
    private val queue: ArrayDeque<SearchResultList?> = ArrayDeque()

    fun enqueue(vararg responses: SearchResultList?) {
        responses.forEach { queue.addLast(it) }
    }

    fun clear() {
        queue.clear()
    }

    fun hasResponses(): Boolean = queue.isNotEmpty()

    fun nextOr(default: SearchResultList?): SearchResultList? = if (queue.isNotEmpty()) queue.removeFirst() else default
}

/**
 * Fake LocationRepository with fully configurable flows, search behavior, and test hooks.
 *
 * - `searchResultListFlow` starts at [initialSearchResultList] (default: `null` == no search yet).
 * - `submitSearchQuery(mobilityNetworkId, query)` invokes [onSubmit] then:
 *     1) If there are queued responses (via [enqueueSearchResponses]), it emits them in order.
 *     2) Otherwise it uses [searchStub] which can emit one or more values through the `emit` callback.
 *
 * Extra test helpers:
 * - [enqueueSearchResponses] to deterministically drive Loading/partial/final sequences on next submit.
 * - [emitSearchSuccess] to push a final "success" style value immediately (no submit required).
 * - [emitSearch] (and legacy [updateSearchResults]) to push any value immediately.
 */
internal class FakeEmptyLocationRepository(
    // trip-origin
    initialTripOrigin: TripStep.OriginStationStep? = null,
    // initial destinationStation
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    // initial destination
    initialDestination: TripStep.Destination? = null,
    // initial value for searchResultListFlow; null means "no search yet"
    private val initialSearchResultList: SearchResultList? = null,
    // stub invoked on submit; use `emit(...)` to publish partial/final results
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        query: String,
        emit: suspend (SearchResultList?) -> Unit,
    ) -> Unit = { _, _, emit -> emit(initialSearchResultList) },
    // optional callback invoked on each submitSearchQuery
    private val onSubmit: suspend (mobilityNetworkId: String?, query: String) -> Unit = { _, _ -> },
) : LocationRepositoryInterface {
    // user-location = empty SharedFlow with replay=1 (no initial emission)
    private val _originFlow = MutableSharedFlow<Result<TripStep.Origin>>(replay = 1)
    override val originFlow: SharedFlow<Result<TripStep.Origin>> = _originFlow.asSharedFlow()

    // trip-origin
    private val _tripOriginStationStepFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationStepFlow: StateFlow<TripStep.OriginStationStep?> = _tripOriginStationStepFlow

    override fun setTripOriginStation(originStationStep: TripStep.OriginStationStep?) {
        _tripOriginStationStepFlow.value = originStationStep
    }

    // destinationStation
    private val _tripDestinationStationStepFlow = MutableStateFlow(initialDestinationStationStep)
    override val tripDestinationStationStepFlow: StateFlow<TripStep.DestinationStationStep?> = _tripDestinationStationStepFlow

    override fun setTripDestinationStation(destinationStationStep: TripStep.DestinationStationStep?) {
        _tripDestinationStationStepFlow.value = destinationStationStep
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search results
    private val _searchResultListFlow = MutableStateFlow(initialSearchResultList)
    override val searchResultListFlow: StateFlow<SearchResultList?> = _searchResultListFlow

    private val queued = SearchQueue()

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)

        if (queued.hasResponses()) {
            // deterministic: emit exactly what the test queued for this submit
            while (queued.hasResponses()) {
                _searchResultListFlow.value = queued.nextOr(null)
            }
        } else {
            // fallback: delegate to the stub (can emit 0..n values)
            searchStub(mobilityNetworkId, query) { emission ->
                _searchResultListFlow.value = emission
            }
        }
    }

    /** Test helper: queue responses that will be emitted on the NEXT submitSearchQuery (in order). */
    fun enqueueSearchResponses(vararg responses: SearchResultList?) {
        queued.enqueue(*responses)
    }

    /** Test helper: clear queued responses (no effect on the current flow). */
    fun clearQueuedSearchResponses() = queued.clear()

    /** Test helper: immediately push a "final" success value (no submit required). */
    fun emitSearchSuccess(results: List<SearchResult>) {
        _searchResultListFlow.value = SearchResultList(resultList = results, isPartial = false)
    }

    /** Test helper: immediately push any search value (partial or final). */
    fun emitSearch(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }

    /** Legacy name kept for backward compatibility. */
    fun updateSearchResults(value: SearchResultList?) = emitSearch(value)
}

/**
 * Fake LocationRepository that emits one successful user-location, supports trip-origin/destination,
 * and provides configurable search behavior and test hooks.
 */
internal open class FakeSuccessLocationRepository(
    private val coordinatesResult: Result<Coordinates> =
        Result.success(Coordinates(latitude = 45.53543, longitude = -73.5822)),
    initialTripOrigin: TripStep.OriginStationStep? = null,
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    initialDestination: TripStep.Destination? = null,
    private val initialSearchResultList: SearchResultList? = null,
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        query: String,
        emit: suspend (SearchResultList?) -> Unit,
    ) -> Unit = { _, _, emit -> emit(initialSearchResultList) },
    private val onSubmit: suspend (mobilityNetworkId: String?, query: String) -> Unit = { _, _ -> },
) : LocationRepositoryInterface {
    // user-location (success)
    private val _originFlow =
        MutableSharedFlow<Result<TripStep.Origin>>(replay = 1).apply {
            val coords =
                coordinatesResult.getOrNull()
                    ?: error("coordinatesResult must be success for FakeSuccessLocationRepository")
            tryEmit(Result.success(TripStep.Origin(coordinates = coords)))
        }
    override val originFlow: SharedFlow<Result<TripStep.Origin>> = _originFlow.asSharedFlow()

    // trip-origin
    private val _tripOriginStationStepFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationStepFlow: StateFlow<TripStep.OriginStationStep?> = _tripOriginStationStepFlow

    override fun setTripOriginStation(originStationStep: TripStep.OriginStationStep?) {
        _tripOriginStationStepFlow.value = originStationStep
    }

    // destinationStation
    private val _tripDestinationStationStepFlow = MutableStateFlow(initialDestinationStationStep)
    override val tripDestinationStationStepFlow: StateFlow<TripStep.DestinationStationStep?> = _tripDestinationStationStepFlow

    override fun setTripDestinationStation(destinationStationStep: TripStep.DestinationStationStep?) {
        _tripDestinationStationStepFlow.value = destinationStationStep
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search results
    private val _searchResultListFlow = MutableStateFlow(initialSearchResultList)
    override val searchResultListFlow: StateFlow<SearchResultList?> = _searchResultListFlow

    private val queued = SearchQueue()

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)

        if (queued.hasResponses()) {
            while (queued.hasResponses()) {
                _searchResultListFlow.value = queued.nextOr(null)
            }
        } else {
            searchStub(mobilityNetworkId, query) { emission ->
                _searchResultListFlow.value = emission
            }
        }
    }

    fun enqueueSearchResponses(vararg responses: SearchResultList?) {
        queued.enqueue(*responses)
    }

    fun clearQueuedSearchResponses() = queued.clear()

    fun emitSearchSuccess(results: List<SearchResult>) {
        _searchResultListFlow.value = SearchResultList(resultList = results, isPartial = false)
    }

    fun emitSearch(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }

    fun updateSearchResults(value: SearchResultList?) = emitSearch(value)
}

/**
 * Fake LocationRepository that emits one failure for user-location, supports trip-origin/destination,
 * and provides configurable search behavior and test hooks.
 */
internal class FakeFailureLocationRepository(
    private val locationException: Exception,
    initialTripOrigin: TripStep.OriginStationStep? = null,
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    initialDestination: TripStep.Destination? = null,
    private val initialSearchResultList: SearchResultList? = null,
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        query: String,
        emit: suspend (SearchResultList?) -> Unit,
    ) -> Unit = { _, _, emit -> emit(initialSearchResultList) },
    private val onSubmit: suspend (mobilityNetworkId: String?, query: String) -> Unit = { _, _ -> },
) : LocationRepositoryInterface {
    // user-location (failure)
    private val _originFlow =
        MutableSharedFlow<Result<TripStep.Origin>>(replay = 1).apply {
            tryEmit(Result.failure(locationException))
        }
    override val originFlow: SharedFlow<Result<TripStep.Origin>> = _originFlow.asSharedFlow()

    // trip-origin
    private val _tripOriginStationStepFlow = MutableStateFlow(initialTripOrigin)
    override val tripOriginStationStepFlow: StateFlow<TripStep.OriginStationStep?> = _tripOriginStationStepFlow

    override fun setTripOriginStation(originStationStep: TripStep.OriginStationStep?) {
        _tripOriginStationStepFlow.value = originStationStep
    }

    // destinationStation
    private val _tripDestinationStationStepFlow = MutableStateFlow(initialDestinationStationStep)
    override val tripDestinationStationStepFlow: StateFlow<TripStep.DestinationStationStep?> = _tripDestinationStationStepFlow

    override fun setTripDestinationStation(destinationStationStep: TripStep.DestinationStationStep?) {
        _tripDestinationStationStepFlow.value = destinationStationStep
    }

    // destination
    private val _tripDestinationFlow = MutableStateFlow(initialDestination)
    override val tripDestinationFlow: StateFlow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    // search results
    private val _searchResultListFlow = MutableStateFlow(initialSearchResultList)
    override val searchResultListFlow: StateFlow<SearchResultList?> = _searchResultListFlow

    private val queued = SearchQueue()

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)

        if (queued.hasResponses()) {
            while (queued.hasResponses()) {
                _searchResultListFlow.value = queued.nextOr(null)
            }
        } else {
            searchStub(mobilityNetworkId, query) { emission ->
                _searchResultListFlow.value = emission
            }
        }
    }

    fun enqueueSearchResponses(vararg responses: SearchResultList?) {
        queued.enqueue(*responses)
    }

    fun clearQueuedSearchResponses() = queued.clear()

    fun emitSearchSuccess(results: List<SearchResult>) {
        _searchResultListFlow.value = SearchResultList(resultList = results, isPartial = false)
    }

    fun emitSearch(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }

    fun updateSearchResults(value: SearchResultList?) = emitSearch(value)
}
