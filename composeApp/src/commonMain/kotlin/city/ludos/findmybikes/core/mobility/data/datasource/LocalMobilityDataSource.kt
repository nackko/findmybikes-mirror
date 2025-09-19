/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import kotlinx.coroutines.flow.Flow

interface LocalMobilityDataSource {
    suspend fun markAllStationsAsNotCurrentForNetwork(networkId: String)

    suspend fun deleteUntouchedStationsForNetwork(networkId: String)

    fun getStationListByMobilityNetwork(networkId: String): Flow<List<Station>>

    fun getStationByIdForMobilityNetwork(
        mobilityNetworkId: String,
        stationId: String,
    ): Flow<Station?>

    fun getMobilityNetworkById(networkId: String): Flow<MobilityNetworkDetails?>

    suspend fun upsertStationListForMobilityNetwork(
        networkId: String,
        stationList: List<Station>,
    )

    suspend fun markAllMobilityNetworkAsNotCurrent()

    suspend fun deleteUntouchedMobilityNetworks()

    suspend fun getMobilityNetworkList(): List<MobilityNetworkDetails>

    suspend fun upsertMobilityNetworkList(networkList: List<MobilityNetworkDetails>)
}
