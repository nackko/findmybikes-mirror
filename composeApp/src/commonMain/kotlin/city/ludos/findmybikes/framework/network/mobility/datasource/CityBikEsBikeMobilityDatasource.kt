/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.mobility.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.RemoteMobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.framework.network.mobility.api.CityBikEsApi

class CityBikEsBikeMobilityDatasource(
    private val api: CityBikEsApi,
    private val mobilityNetworkStatusMapper: (
        MobilityNetworkStatusResponseDto,
    ) -> MobilityNetworkStatus = { responseDto -> responseDto.toDomain() },
    private val mobilityNetworkListMapper: (
        MobilityNetworkListResponseDto,
    ) -> List<MobilityNetworkDetails> = { responseDto -> responseDto.toDomain() },
) : RemoteMobilityDataSource {
    override suspend fun getStationListByMobilityNetwork(networkId: String): Result<List<Station>> =
        runCatching {
            api.getNetworkStatus(networkId = networkId).fold(
                onSuccess = { status -> mobilityNetworkStatusMapper(status).stationList },
                onFailure = { exception -> throw exception },
            )
        }

    override suspend fun getMobilityNetworkList(): Result<List<MobilityNetworkDetails>> =
        runCatching {
            api.getNetworkList().fold(
                onSuccess = { list -> mobilityNetworkListMapper(list) },
                onFailure = { exception -> throw exception },
            )
        }
}
