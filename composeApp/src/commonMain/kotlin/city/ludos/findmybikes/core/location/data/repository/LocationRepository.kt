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
import city.ludos.findmybikes.core.domain.location.entity.SearchResultList
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.core.location.data.datasource.dto.toDomain
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStation
import city.ludos.findmybikes.core.mobility.domain.entity.toSearchResult
import co.touchlab.kermit.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LocationRepository(
    userLocationDataSource: UserLocationDataSource,
    private val remoteSearchLocationDataSource: RemoteSearchLocationDataSource,
    private val localSearchLocationDataSource: LocalSearchLocationDataSource,
    userLocationResultMapper: (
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
    private val remoteSearchResultListMapper: (
        SearchResponseDto,
    ) -> List<SearchResult> = { responseDto ->
        responseDto.map { searchResultDto ->
            searchResultDto.toDomain()
        }
    },
    private val scope: CoroutineScope,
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

    private val _searchResultListFlow =
        MutableStateFlow<SearchResultList?>(null)

    override val searchResultListFlow: StateFlow<SearchResultList?> = _searchResultListFlow

    private var searchJob: Job? = null

    override suspend fun submitSearchQuery(
        mobilityNetworkId: String?,
        query: String,
    ) {
        searchJob?.cancel()

        if (query.isBlank()) {
            _searchResultListFlow.value = null
            return
        }

        if (mobilityNetworkId == null) {
            throw MobilityNetworkException.NullId
        }

        searchJob =
            scope.launch {
                try {
                    val local = fetchLocalResults(mobilityNetworkId, query)
                    if (isActive) emitPartial(local)

                    val remote = fetchRemoteResults(query)
                    if (isActive) emitFinal(local, remote)
                } catch (exception: CancellationException) {
                    // do not swallow cancellation
                    throw exception
                } catch (t: Exception) {
                    Logger.d("SearchException", t)
                    _searchResultListFlow.value = null
                }
            }
    }

    private suspend fun fetchLocalResults(
        networkId: String,
        query: String,
    ): List<SearchResult> =
        try {
            localSearchLocationDataSource
                .searchStationByNameContains(networkId, query)
                .map { it.toSearchResult() }
        } catch (exception: CancellationException) {
            throw exception
        } catch (t: Exception) {
            Logger.d("SearchException", t)
            emptyList()
        }

    private suspend fun fetchRemoteResults(query: String): List<SearchResult> =
        try {
            remoteSearchLocationDataSource
                .submitSearchQuery(query)
                .getOrNull()
                ?.let { remoteSearchResultListMapper(it) }
                ?: emptyList()
        } catch (exception: CancellationException) {
            throw exception
        } catch (t: Exception) {
            Logger.d("SearchException", t)
            emptyList()
        }

    private fun emitPartial(local: List<SearchResult>) {
        if (local.isNotEmpty()) {
            _searchResultListFlow.value =
                SearchResultList(
                    resultList = local,
                    isPartial = true,
                )
        }
    }

    private fun emitFinal(
        local: List<SearchResult>,
        remote: List<SearchResult>,
    ) {
        val merged = mergeLocalAndRemoteResultList(local, remote)
        _searchResultListFlow.value =
            SearchResultList(
                resultList = merged,
                isPartial = false,
            )
    }

    private val _originUserFlow =
        userLocationDataSource
            .getLocationFlow()
            .map(transform = userLocationResultMapper)
            .distinctUntilFar(thresholdMeters = LOCATION_UPDATE_DISTANCE_THRESHOLD_METERS)
            .stateIn(
                scope = scope,
                started = Eagerly,
                initialValue = Result.failure(exception = UserLocationUpdateException.Waiting),
            )

    override val originUserFlow: StateFlow<Result<TripStep.OriginUser>> = _originUserFlow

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

fun Flow<Result<TripStep.OriginUser>>.distinctUntilFar(thresholdMeters: Double): Flow<Result<TripStep.OriginUser>> {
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
