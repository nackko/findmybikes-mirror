/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto

interface MobilityDataSource {
    suspend fun getStatus(networkId: String): Result<MobilityNetworkStatusResponseDto>

    suspend fun getList(): Result<MobilityNetworkListResponseDto>
}
