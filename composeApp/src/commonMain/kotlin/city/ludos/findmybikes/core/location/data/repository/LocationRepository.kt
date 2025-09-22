/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSourceInterface
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.location.domain.entity.SearchState
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStationStep
import city.ludos.findmybikes.core.mobility.domain.entity.toSearchResult
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transform

class LocationRepository(
    userLocationDataSource: UserLocationDataSource,
    private val remoteSearchLocationDataSource: RemoteSearchLocationDataSource,
    private val localSearchLocationDataSourceInterface: LocalSearchLocationDataSourceInterface,
    userLocationResultMapper: (
        Result<Coordinates>,
    ) -> Result<TripStep.Origin> = { locationResult ->
        locationResult.fold(
            onSuccess = { userCoordinates ->
                Result.success(
                    value =
                        TripStep.Origin(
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
    private val scope: CoroutineScope,
) : LocationRepositoryInterface {
    private val _tripOriginStationStepFlow =
        MutableStateFlow<OriginStationStep?>(null)

    override val tripOriginStationStepFlow: StateFlow<OriginStationStep?> = _tripOriginStationStepFlow

    override fun setTripOriginStation(originStationStep: OriginStationStep?) {
        _tripOriginStationStepFlow.value = originStationStep
    }

    private val _tripDestinationStationStepFlow =
        MutableStateFlow<TripStep.DestinationStationStep?>(null)

    override val tripDestinationStationStepFlow: StateFlow<TripStep.DestinationStationStep?> =
        _tripDestinationStationStepFlow

    override fun setTripDestinationStation(destinationStationStep: TripStep.DestinationStationStep?) {
        _tripDestinationStationStepFlow.value = destinationStationStep
    }

    private val _tripDestinationFlow =
        MutableStateFlow<TripStep.Destination?>(null)

    override val tripDestinationFlow: Flow<TripStep.Destination?> = _tripDestinationFlow

    override fun setTripDestination(destination: TripStep.Destination?) {
        _tripDestinationFlow.value = destination
    }

    private val _searchStateFlow =
        MutableStateFlow<SearchState>(SearchState.Idle)

    override val searchStateFlow: Flow<SearchState> = _searchStateFlow

    override fun submitSearchQuery(
        mobilityNetworkId: String?,
        mobilityNetworkCoordinates: Coordinates,
        query: String,
    ): Flow<SearchState> =
        flow {
            emit(SearchState.Loading)

            if (mobilityNetworkId == null) {
                emit(
                    SearchState.Error(
                        exception = MobilityNetworkException.NullId,
                    ),
                )
            } else {
                try {
                    val local = fetchLocalResults(mobilityNetworkId, query)
                    val partial = SearchState.Success(resultList = local, isLoadingMore = true)
                    _searchStateFlow.value = partial
                    emit(partial)

                    val remote =
                        fetchRemoteResults(
                            query = query,
                            narrowingCircleCenter = mobilityNetworkCoordinates,
                        )

                    val final =
                        SearchState.Success(
                            resultList =
                                mergeLocalAndRemoteResultList(
                                    local = local,
                                    remote = remote,
                                ),
                            isLoadingMore = false,
                        )
                    _searchStateFlow.value = final
                    emit(final)
                } catch (cancellationException: CancellationException) {
                    throw cancellationException
                } catch (exception: Exception) {
                    val errorState = SearchState.Error(exception)
                    _searchStateFlow.value = errorState
                    emit(errorState)
                }
            }
        }

    private suspend fun fetchLocalResults(
        networkId: String,
        query: String,
    ): List<SearchResult> =
        try {
            localSearchLocationDataSourceInterface
                .searchStationByNameContains(networkId, query)
                .map { it.toSearchResult() }
        } catch (exception: CancellationException) {
            throw exception
        } catch (t: Exception) {
            Logger.d("SearchException", t)
            emptyList()
        }

    private suspend fun fetchRemoteResults(
        query: String,
        narrowingCircleCenter: Coordinates,
    ): List<SearchResult> =
        try {
            remoteSearchLocationDataSource
                .submitSearchQuery(
                    query = query,
                    narrowingCircleCenter = narrowingCircleCenter,
                )
        } catch (exception: CancellationException) {
            throw exception
        } catch (t: Exception) {
            Logger.d("SearchException", t)
            emptyList()
        }

    private val _originFlow =
        userLocationDataSource
            .getLocationFlow()
            .map(transform = userLocationResultMapper)
            .distinctUntilFar(thresholdMeters = LOCATION_UPDATE_DISTANCE_THRESHOLD_METERS)
            .stateIn(
                scope = scope,
                started = Eagerly,
                initialValue = Result.failure(exception = UserLocationUpdateException.Waiting),
            )

    override val originFlow: StateFlow<Result<TripStep.Origin>> = _originFlow

    private fun mergeLocalAndRemoteResultList(
        local: List<SearchResult>,
        remote: List<SearchResult>,
    ): List<SearchResult> {
        val merged = LinkedHashSet<SearchResult>()
        merged.addAll(local)
        merged.addAll(remote)
        return merged.toList()
    }
}

fun Flow<Result<TripStep.Origin>>.distinctUntilFar(thresholdMeters: Double): Flow<Result<TripStep.Origin>> {
    var lastCoords: Coordinates? = null
    return transform { result ->
        result
            .onFailure { emit(result) }
            .onSuccess { originUser ->
                val shouldEmit =
                    lastCoords?.let {
                        it.distanceTo(destination = originUser.coordinates).meters >= thresholdMeters
                    } ?: true

                if (shouldEmit) {
                    emit(result)
                    lastCoords = originUser.coordinates
                }
            }
    }
}

private const val LOCATION_UPDATE_DISTANCE_THRESHOLD_METERS = 50.0
