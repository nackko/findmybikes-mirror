/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto

internal class FakeFailureMobilityDataSource(
    private val error: Throwable,
) : MobilityDataSource {
    override suspend fun getStatus(networkId: String): Result<MobilityNetworkStatusResponseDto> = Result.failure(error)

    override suspend fun getList(): Result<MobilityNetworkListResponseDto> = Result.failure(error)
}

internal class FakeSuccessMobilityDataSource(
    private val networkStatusDto: MobilityNetworkStatusResponseDto,
    private val networkListDto: MobilityNetworkListResponseDto,
) : MobilityDataSource {
    override suspend fun getStatus(networkId: String): Result<MobilityNetworkStatusResponseDto> = Result.success(networkStatusDto)

    override suspend fun getList(): Result<MobilityNetworkListResponseDto> = Result.success(networkListDto)
}

internal class FakeThrowingMobilityDataSource(
    private val error: Throwable,
) : MobilityDataSource {
    override suspend fun getStatus(networkId: String): Result<MobilityNetworkStatusResponseDto> = throw error

    override suspend fun getList(): Result<MobilityNetworkListResponseDto> = throw error
}
