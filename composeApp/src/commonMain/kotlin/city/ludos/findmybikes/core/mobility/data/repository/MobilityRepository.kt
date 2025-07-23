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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MobilityRepository(
    private val dataSource: MobilityDataSource,
    private val mapper: (MobilityNetworkStatusResponseDto) -> MobilityNetwork = { responseDto -> responseDto.toDomain() },
    scope: CoroutineScope,
) : MobilityRepositoryInterface {
    private val _statusFlow =
        MutableStateFlow<Result<MobilityNetwork>>(
            Result.failure(Exception("Not loaded")),
        )

    override val statusFlow: StateFlow<Result<MobilityNetwork>> = _statusFlow

    init {
        // initial load
        scope.launch { refreshStatus() }
    }

    override suspend fun refreshStatus() {
        val domainResult: Result<MobilityNetwork> =
            runCatching {
                val dto =
                    dataSource.getMontreal().fold(
                        onSuccess = { it },
                        onFailure = { throw it },
                    )
                mapper(dto)
            }
        _statusFlow.value = domainResult
    }
}
