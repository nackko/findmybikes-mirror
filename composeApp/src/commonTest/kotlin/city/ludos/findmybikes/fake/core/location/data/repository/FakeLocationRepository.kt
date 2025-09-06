/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Fake LocationRepository with fully configurable flows, search behavior, and test hooks.
 *
 * - `searchResultListFlow` starts at [initialSearchResultList] (default: `null` == no search yet).
 * - `submitSearchQuery(mobilityNetworkId, query)` invokes [onSubmit] then [searchStub], which receives
 *   an `emit` callback to push one or many [SearchResultList?] updates (e.g., partial then final).
 */
internal class FakeEmptyLocationRepository(
    // trip-origin
    initialTripOrigin: TripStep.OriginStationStep? = null,
    // initial destinationStation
    initialDestinationStationStep: TripStep.DestinationStationStep? = null,
    // initial destination
    initialDestination: TripStep.Destination? = null,
    // initial value for searchResultListFlow; null means "no search yet"
    initialSearchResultList: SearchResultList? = null,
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

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)
        searchStub(mobilityNetworkId, query) { emission ->
            _searchResultListFlow.value = emission
        }
    }

    /** Test helper: manually push a new search result (supports partial/final). */
    fun updateSearchResults(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }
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
    initialSearchResultList: SearchResultList? = null,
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
            // If this throws in tests, pass a failure Result instead or override the init.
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

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)
        searchStub(mobilityNetworkId, query) { emission ->
            _searchResultListFlow.value = emission
        }
    }

    /** Test helper: manually push a new search result (supports partial/final). */
    fun updateSearchResults(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }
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
    initialSearchResultList: SearchResultList? = null,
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

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        onSubmit(mobilityNetworkId, query)
        searchStub(mobilityNetworkId, query) { emission ->
            _searchResultListFlow.value = emission
        }
    }

    /** Test helper: manually push a new search result (supports partial/final). */
    fun updateSearchResults(value: SearchResultList?) {
        _searchResultListFlow.value = value
    }
}
