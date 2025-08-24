/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station

interface LocalMobilityDataSource {
    suspend fun markAllStationsAsNotCurrentForNetwork(networkId: String)

    suspend fun deleteUntouchedStationsForNetwork(networkId: String)

    suspend fun getStationListByMobilityNetwork(networkId: String): List<Station>

    suspend fun upsertStationListForMobilityNetwork(
        networkId: String,
        stationList: List<Station>,
    )

    suspend fun markAllMobilityNetworkAsNotCurrent()

    suspend fun deleteUntouchedMobilityNetworks()

    suspend fun getMobilityNetworkList(): List<MobilityNetworkDetails>

    suspend fun upsertMobilityNetworkList(networkList: List<MobilityNetworkDetails>)
}
