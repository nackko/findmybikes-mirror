/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.RemoteMobilityDataSource
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station

internal class FakeFailureRemoteMobilityDataSource(
    private val error: Throwable,
) : RemoteMobilityDataSource {
    override suspend fun getStationListByMobilityNetwork(networkId: String): Result<List<Station>> = Result.failure(error)

    override suspend fun getMobilityNetworkList(): Result<List<MobilityNetworkDetails>> = Result.failure(error)
}

internal class FakeSuccessRemoteMobilityDataSource(
    private val stationList: List<Station>,
    private val networkDetailsList: List<MobilityNetworkDetails>,
) : RemoteMobilityDataSource {
    override suspend fun getStationListByMobilityNetwork(networkId: String): Result<List<Station>> = Result.success(stationList)

    override suspend fun getMobilityNetworkList(): Result<List<MobilityNetworkDetails>> = Result.success(networkDetailsList)
}

internal class FakeThrowingRemoteMobilityDataSource(
    private val error: Throwable,
) : RemoteMobilityDataSource {
    override suspend fun getStationListByMobilityNetwork(networkId: String): Result<List<Station>> = throw error

    override suspend fun getMobilityNetworkList(): Result<List<MobilityNetworkDetails>> = throw error
}
