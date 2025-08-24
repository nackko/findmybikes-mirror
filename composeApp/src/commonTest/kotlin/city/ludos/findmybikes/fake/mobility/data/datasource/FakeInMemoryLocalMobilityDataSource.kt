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

internal class FakeInMemoryLocalMobilityDataSource(
    initialNetworkList: List<MobilityNetworkDetails> = emptyList(),
    initialStationsByNetwork: Map<String, List<Station>> = emptyMap(),
) : LocalMobilityDataSource {
    // In-memory storage
    private val networks = initialNetworkList.toMutableList()
    private val stationsByNetwork = initialStationsByNetwork.mapValues { it.value.toMutableList() }.toMutableMap()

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

    override suspend fun getStationListByMobilityNetwork(networkId: String): List<Station> =
        stationsByNetwork[networkId]?.toList() ?: emptyList()

    override suspend fun upsertStationListForMobilityNetwork(
        networkId: String,
        stationList: List<Station>,
    ) {
        upsertedStationsByNetwork[networkId] = stationList
        stationsByNetwork[networkId] = stationList.toMutableList()
    }

    // --- Mobility networks (global) ---

    override suspend fun markAllMobilityNetworkAsNotCurrent() {
        markAllNetworksCalledCount += 1
    }

    override suspend fun deleteUntouchedMobilityNetworks() {
        deleteUntouchedNetworksCalledCount += 1
    }

    override suspend fun getMobilityNetworkList(): List<MobilityNetworkDetails> = networks.toList()

    override suspend fun upsertMobilityNetworkList(networkList: List<MobilityNetworkDetails>) {
        upsertedNetworkList = networkList
        networks.clear()
        networks.addAll(networkList)
    }
}
