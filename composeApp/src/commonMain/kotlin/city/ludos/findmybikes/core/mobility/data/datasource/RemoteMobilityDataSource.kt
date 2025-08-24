/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station

interface RemoteMobilityDataSource {
    suspend fun getStationListByMobilityNetwork(networkId: String): Result<List<Station>>

    suspend fun getMobilityNetworkList(): Result<List<MobilityNetworkDetails>>
}
