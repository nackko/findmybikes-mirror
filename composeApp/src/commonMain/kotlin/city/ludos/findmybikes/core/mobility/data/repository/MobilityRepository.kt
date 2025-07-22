/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MobilityRepository(
    private val dataSource: MobilityDataSource,
    private val mapper: (MobilityNetworkStatusResponseDto) -> MobilityNetwork = { it.toDomain() },
) : MobilityRepositoryInterface {
    override fun getMontreal(): Flow<Result<MobilityNetwork>> =
        flow {
            emit(
                runCatching {
                    dataSource
                        .getMontreal()
                        .map { dto -> mapper(dto) }
                        .getOrThrow()
                },
            )
        }
}
