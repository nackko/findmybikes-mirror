/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import kotlinx.coroutines.flow.StateFlow

interface MobilityRepositoryInterface {
    val currentMobilityNetworkStationListFlow: StateFlow<Result<List<Station>>>

    suspend fun refreshMobilityNetworkStationList(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ): Result<DataSource>

    suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>>

    val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> // todo: FMB-175 -- Flow from db

    fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails)
}

enum class DataSource { LOCAL, REMOTE }
