/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import kotlinx.coroutines.flow.Flow

interface MobilityRepositoryInterface {
    val currentMobilityNetworkStationListFlow: Flow<List<Station>>

    val currentMobilityNetworkIdFlow: Flow<String?>

    fun getStationStatusById(stationId: String): Flow<Station?>

    suspend fun refreshCurrentMobilityNetworkStationList(allowLocalData: Boolean): Result<DataSource>

    suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>>

    val currentMobilityNetworkDetailsFlow: Flow<MobilityNetworkDetails?>

    fun setCurrentMobilityNetworkId(mobilityNetworkId: String)
}

enum class DataSource { LOCAL, REMOTE }
