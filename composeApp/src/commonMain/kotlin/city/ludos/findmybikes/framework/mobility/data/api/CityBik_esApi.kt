/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.data.api

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.framework.mobility.data.api.MobilityNetworkListResource.MobilityNetworkStatusResource
import city.ludos.findmybikes.framework.network.executeToResult
import io.ktor.client.HttpClient

@Suppress("ClassName")
class CityBik_esApi(
    private val httpClient: HttpClient,
) {
    suspend fun getNetworkStatus(networkId: String): Result<MobilityNetworkStatusResponseDto> =
        httpClient.executeToResult(resource = MobilityNetworkStatusResource(networkId = networkId))

    suspend fun getNetworkList(): Result<MobilityNetworkListResponseDto> =
        httpClient.executeToResult(resource = MobilityNetworkListResource)
}
