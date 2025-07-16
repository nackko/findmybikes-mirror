/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto

internal class FakeFailureMobilityDataSource(
    private val error: Throwable,
) : MobilityDataSource {
    override suspend fun getMontreal(): Result<MobilityNetworkStatusResponseDto> = Result.failure(error)
}

internal class FakeSuccessMobilityDataSource(
    private val dto: MobilityNetworkStatusResponseDto,
) : MobilityDataSource {
    override suspend fun getMontreal(): Result<MobilityNetworkStatusResponseDto> = Result.success(dto)
}

internal class FakeThrowingMobilityDataSource(
    private val error: Throwable,
) : MobilityDataSource {
    override suspend fun getMontreal(): Result<MobilityNetworkStatusResponseDto> = throw error
}
