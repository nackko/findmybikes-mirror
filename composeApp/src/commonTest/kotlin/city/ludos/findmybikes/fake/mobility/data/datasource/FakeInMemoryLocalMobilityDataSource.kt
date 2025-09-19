/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.LocalMobilityDataSource
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class FakeInMemoryLocalMobilityDataSource(
    initialNetworkList: List<MobilityNetworkDetails> = emptyList(),
    initialStationsByNetwork: Map<String, List<Station>> = emptyMap(),
) : LocalMobilityDataSource {
    // In-memory storage (stateful to support Flow APIs)
    private val networksFlow = MutableStateFlow(initialNetworkList.toList())
    private val stationsByNetworkFlow =
        MutableStateFlow(initialStationsByNetwork.mapValues { it.value.toList() }.toMutableMap())

    // Call tracking for assertions
    val markedStationsForNetworks = mutableListOf<String>()
    val deletedStationsForNetworks = mutableListOf<String>()
    val upsertedStationsByNetwork = mutableMapOf<String, List<Station>>()

    var markAllNetworksCalledCount: Int = 0
    var deleteUntouchedNetworksCalledCount: Int = 0
    var upsertedNetworkList: List<MobilityNetworkDetails>? = null

    // --- Stations (per network) ---

    override suspend fun markAllStationsAsNotCurrentForNetwork(networkId: String) {
        markedStationsForNetworks += networkId
        // no-op on stored data (flag is tracked via call list)
    }

    override suspend fun deleteUntouchedStationsForNetwork(networkId: String) {
        deletedStationsForNetworks += networkId
        // no-op on stored data (we don't model untouched vs current in fake)
    }

    override fun getStationByIdForMobilityNetwork(
        mobilityNetworkId: String,
        stationId: String,
    ): Flow<Station?> =
        stationsByNetworkFlow.map { map ->
            map[mobilityNetworkId]?.firstOrNull { it.id == stationId }
        }

    override fun getMobilityNetworkById(networkId: String): Flow<MobilityNetworkDetails?> =
        networksFlow.map { list -> list.firstOrNull { it.id == networkId } }

    override fun getStationListByMobilityNetwork(networkId: String): Flow<List<Station>> =
        stationsByNetworkFlow.map { map -> map[networkId] ?: emptyList() }

    override suspend fun upsertStationListForMobilityNetwork(
        networkId: String,
        stationList: List<Station>,
    ) {
        upsertedStationsByNetwork[networkId] = stationList
        stationsByNetworkFlow.update { current ->
            current.toMutableMap().also { it[networkId] = stationList.toList() }
        }
    }

    // --- Mobility networks (global) ---

    override suspend fun markAllMobilityNetworkAsNotCurrent() {
        markAllNetworksCalledCount += 1
    }

    override suspend fun deleteUntouchedMobilityNetworks() {
        deleteUntouchedNetworksCalledCount += 1
    }

    override suspend fun getMobilityNetworkList(): List<MobilityNetworkDetails> = networksFlow.value.toList()

    override suspend fun upsertMobilityNetworkList(networkList: List<MobilityNetworkDetails>) {
        upsertedNetworkList = networkList.toList()
        networksFlow.value = networkList.toList()
    }
}
