/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.framework.mobility.data.api.CityBik_esApi

@Suppress("ClassName")
class CityBik_esBikeMobilityDatasource(
    private val api: CityBik_esApi,
) : MobilityDataSource {
    override suspend fun getStatus(networkId: String): Result<MobilityNetworkStatusResponseDto> =
        api.getNetworkStatus(networkId = networkId)

    override suspend fun getList(): Result<MobilityNetworkListResponseDto> = api.getNetworkList()
}
