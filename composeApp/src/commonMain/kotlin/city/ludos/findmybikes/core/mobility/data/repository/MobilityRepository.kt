/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.domain.MobilityNetworkException.NullId
import city.ludos.findmybikes.core.mobility.data.datasource.LocalMobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.RemoteMobilityDataSource
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MobilityRepository(
    private val remoteDataSource: RemoteMobilityDataSource,
    private val localDataSource: LocalMobilityDataSource,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkDetailsFlow =
        MutableStateFlow<MobilityNetworkDetails?>(null)

    override val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> = _currentMobilityNetworkDetailsFlow

    override fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails) {
        _currentMobilityNetworkDetailsFlow.value = mobilityNetworkDetails
    }

    private val _currentMobilityNetworkStationListFlow =
        MutableStateFlow<Result<List<Station>>>(
            Result.failure(MobilityNetworkException.NotLoaded),
        )

    override val currentMobilityNetworkStationListFlow: StateFlow<Result<List<Station>>> = _currentMobilityNetworkStationListFlow

    override suspend fun refreshMobilityNetworkStationList(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ) {
        _currentMobilityNetworkStationListFlow.value =
            runCatching {
                mobilityNetworkId?.let { networkId ->
                    if (allowLocalData) {
                        localDataSource
                            .getStationListByMobilityNetwork(networkId = networkId)
                            .ifEmpty {
                                Logger.d("empty station list local data source -- fetching remote data")
                                fetchAndCacheStationListForMobilityNetwork(mobilityNetworkId = networkId)
                            }
                    } else {
                        Logger.d("Station list local data disallowed -- fetching remote data")
                        fetchAndCacheStationListForMobilityNetwork(mobilityNetworkId = networkId)
                    }
                } ?: throw NullId
            }
    }

    override suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>> =
        runCatching {
            if (allowLocalData) {
                localDataSource.getMobilityNetworkList().ifEmpty {
                    Logger.d("empty local data source -- fetching remote data")
                    fetchAndCacheMobilityNetworkList()
                }
            } else {
                Logger.d("local data disallowed -- fetching remote data")
                fetchAndCacheMobilityNetworkList()
            }
        }

    private suspend fun fetchAndCacheMobilityNetworkList(): List<MobilityNetworkDetails> =
        remoteDataSource.getMobilityNetworkList().fold(
            onSuccess = { networkList ->
                Logger.d("fetchAndCacheMobilityNetworkList")
                localDataSource.markAllMobilityNetworkAsNotCurrent()
                localDataSource.upsertMobilityNetworkList(networkList = networkList)
                Logger.d("Data saved in db")
                localDataSource.deleteUntouchedMobilityNetworks()
                networkList
            },
            onFailure = { exception -> throw exception },
        )

    private suspend fun fetchAndCacheStationListForMobilityNetwork(mobilityNetworkId: String): List<Station> =
        remoteDataSource.getStationListByMobilityNetwork(networkId = mobilityNetworkId).fold(
            onSuccess = { stationList ->
                Logger.d("fetchAndCacheStationListForNetwork")
                localDataSource.markAllStationsAsNotCurrentForNetwork(networkId = mobilityNetworkId)
                localDataSource.upsertStationListForMobilityNetwork(
                    networkId = mobilityNetworkId,
                    stationList = stationList,
                )
                Logger.d("Data saved in db")
                localDataSource.deleteUntouchedStationsForNetwork(networkId = mobilityNetworkId)
                stationList
            },
            onFailure = { exception -> throw exception },
        )
}
