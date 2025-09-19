/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.data.datasource.LocalMobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.RemoteMobilityDataSource
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import co.touchlab.kermit.Logger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class MobilityRepository(
    private val remoteDataSource: RemoteMobilityDataSource,
    private val localDataSource: LocalMobilityDataSource,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkIdFlow = MutableStateFlow<String?>(null)

    override val currentMobilityNetworkIdFlow: Flow<String?> = _currentMobilityNetworkIdFlow

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
    }

    override val currentMobilityNetworkDetailsFlow: Flow<MobilityNetworkDetails?> =
        _currentMobilityNetworkIdFlow.flatMapLatest { networkId ->
            networkId?.let {
                localDataSource.getMobilityNetworkById(networkId)
            } ?: flowOf(null)
        }

    override val currentMobilityNetworkStationListFlow =
        _currentMobilityNetworkIdFlow.flatMapLatest { networkId ->
            networkId?.let {
                localDataSource.getStationListByMobilityNetwork(
                    networkId = networkId,
                )
            } ?: flowOf(emptyList())
        }

    override fun getStationStatusById(stationId: String): Flow<Station?> =
        _currentMobilityNetworkIdFlow
            .flatMapLatest { networkId ->
                networkId?.let {
                    localDataSource.getStationByIdForMobilityNetwork(
                        mobilityNetworkId = networkId,
                        stationId = stationId,
                    )
                } ?: flowOf(null)
            }

    override suspend fun refreshCurrentMobilityNetworkStationList(allowLocalData: Boolean): Result<DataSource> =
        runCatching {
            val networkId =
                _currentMobilityNetworkIdFlow
                    .filterNotNull()
                    .first()

            if (allowLocalData) {
                val local = localDataSource.getStationListByMobilityNetwork(networkId).first()
                if (local.isNotEmpty()) {
                    return@runCatching DataSource.LOCAL
                }
            }

            fetchAndCacheStationListForMobilityNetwork(networkId)
            setCurrentMobilityNetworkId(networkId)
            DataSource.REMOTE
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
