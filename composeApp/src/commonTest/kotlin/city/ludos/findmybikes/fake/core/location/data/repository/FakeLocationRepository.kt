/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow

// -----------------------------
// Shared helper (internal only)
// -----------------------------
private class SearchQueue<S> {
    private val queue: ArrayDeque<S> = ArrayDeque()

    fun enqueue(vararg responses: S) {
        responses.forEach { queue.addLast(it) }
    }

    fun clear() {
        queue.clear()
    }

    fun hasResponses(): Boolean = queue.isNotEmpty()

    fun removeFirst(): S = queue.removeFirst()
}

/**
 * Fake LocationRepository with fully configurable flows and search behavior (no initial user origin).
 *
 * - `searchStateFlow` replays the latest `SearchState` (if any).
 * - `submitSearchQuery(...)` invokes [onSubmit] then:
 *     1) If there are queued states (via [enqueueSearchStates]), emits them in order (to both the returned Flow and the shared flow).
 *     2) Otherwise calls [searchStub], which may push 0..n states through the provided `emit`.
 */
internal class FakeEmptyLocationRepository(
    // trip-origin
    initialTripOrigin: TripStep.OriginStationStep? = null,
    // initial destinationStation
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    // initial destination
    initialDestination: TripStep.Destination? = null,
    // optional initial search state (if you want searchStateFlow to have a value immediately)
    private val initialSearchState: SearchState? = null,
    // stub invoked on submit; use `emit(state)` to publish states
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
        emit: suspend (SearchState) -> Unit,
    ) -> Unit = { _, _, _, _ -> },
    // optional callback invoked on each submitSearchQuery
    private val onSubmit: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ) -> Unit = { _, _, _ -> },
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

    // search state (shared)
    private val _searchStateFlow =
        MutableSharedFlow<SearchState>(replay = 1).apply {
            initialSearchState?.let { tryEmit(it) }
        }
    override val searchStateFlow: Flow<SearchState> = _searchStateFlow

    private val queued = SearchQueue<SearchState>()

    override fun submitSearchQuery(
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ): Flow<SearchState> =
        flow {
            onSubmit(mobilityNetworkId, mobilityNetworkCoordinates, query)

            if (queued.hasResponses()) {
                while (queued.hasResponses()) {
                    val next = queued.removeFirst()
                    _searchStateFlow.emit(next)
                    emit(next)
                }
            } else {
                searchStub(mobilityNetworkId, mobilityNetworkCoordinates, query) { state ->
                    _searchStateFlow.emit(state)
                    emit(state)
                }
            }
        }

    /** Test helper: queue states that will be emitted on the NEXT submitSearchQuery (in order). */
    fun enqueueSearchStates(vararg states: SearchState) {
        queued.enqueue(*states)
    }

    /** Test helper: clear queued states (no effect on the current flow). */
    fun clearQueuedSearchStates() = queued.clear()

    /** Test helper: immediately push a state to the shared flow (no submit required). */
    fun emitSearchState(state: SearchState) {
        _searchStateFlow.tryEmit(state)
    }
}

/**
 * Fake LocationRepository that emits a successful user-origin once, supports trip-origin/destination,
 * and provides configurable search behavior and test hooks.
 */
internal open class FakeSuccessLocationRepository(
    private val coordinatesResult: Result<Coordinates> =
        Result.success(Coordinates(latitude = 45.53543, longitude = -73.5822)),
    initialTripOrigin: TripStep.OriginStationStep? = null,
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    initialDestination: TripStep.Destination? = null,
    private val initialSearchState: SearchState? = null,
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
        emit: suspend (SearchState) -> Unit,
    ) -> Unit = { _, _, _, _ -> },
    private val onSubmit: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ) -> Unit = { _, _, _ -> },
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

    // search state (shared)
    private val _searchStateFlow =
        MutableSharedFlow<SearchState>(replay = 1).apply {
            initialSearchState?.let { tryEmit(it) }
        }
    override val searchStateFlow: Flow<SearchState> = _searchStateFlow

    private val queued = SearchQueue<SearchState>()

    override fun submitSearchQuery(
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ): Flow<SearchState> =
        flow {
            onSubmit(mobilityNetworkId, mobilityNetworkCoordinates, query)

            if (queued.hasResponses()) {
                while (queued.hasResponses()) {
                    val next = queued.removeFirst()
                    _searchStateFlow.emit(next)
                    emit(next)
                }
            } else {
                searchStub(mobilityNetworkId, mobilityNetworkCoordinates, query) { state ->
                    _searchStateFlow.emit(state)
                    emit(state)
                }
            }
        }

    fun enqueueSearchStates(vararg states: SearchState) {
        queued.enqueue(*states)
    }

    fun clearQueuedSearchStates() = queued.clear()

    fun emitSearchState(state: SearchState) {
        _searchStateFlow.tryEmit(state)
    }
}

/**
 * Fake LocationRepository that emits a failure for user-origin once, supports trip-origin/destination,
 * and provides configurable search behavior and test hooks.
 */
internal class FakeFailureLocationRepository(
    private val locationException: Exception,
    initialTripOrigin: TripStep.OriginStationStep? = null,
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    initialDestination: TripStep.Destination? = null,
    private val initialSearchState: SearchState? = null,
    private val searchStub: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
        emit: suspend (SearchState) -> Unit,
    ) -> Unit = { _, _, _, _ -> },
    private val onSubmit: suspend (
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ) -> Unit = { _, _, _ -> },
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

    // search state (shared)
    private val _searchStateFlow =
        MutableSharedFlow<SearchState>(replay = 1).apply {
            initialSearchState?.let { tryEmit(it) }
        }
    override val searchStateFlow: Flow<SearchState> = _searchStateFlow

    private val queued = SearchQueue<SearchState>()

    override fun submitSearchQuery(
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ): Flow<SearchState> =
        flow {
            onSubmit(mobilityNetworkId, mobilityNetworkCoordinates, query)

            if (queued.hasResponses()) {
                while (queued.hasResponses()) {
                    val next = queued.removeFirst()
                    _searchStateFlow.emit(next)
                    emit(next)
                }
            } else {
                searchStub(mobilityNetworkId, mobilityNetworkCoordinates, query) { state ->
                    _searchStateFlow.emit(state)
                    emit(state)
                }
            }
        }

    fun enqueueSearchStates(vararg states: SearchState) {
        queued.enqueue(*states)
    }

    fun clearQueuedSearchStates() = queued.clear()

    fun emitSearchState(state: SearchState) {
        _searchStateFlow.tryEmit(state)
    }
}
