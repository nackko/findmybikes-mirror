/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MobilityRepository(
    private val dataSource: MobilityDataSource,
    private val mobilityNetworkStatusMapper: (
        MobilityNetworkStatusResponseDto,
    ) -> MobilityNetworkStatus = { responseDto -> responseDto.toDomain() },
    private val mobilityNetworkListMapper: (
        MobilityNetworkListResponseDto,
    ) -> List<MobilityNetworkLocation> = { responseDto -> responseDto.toDomain() },
    scope: CoroutineScope,
) : MobilityRepositoryInterface {
    private val _statusFlow =
        MutableStateFlow<Result<MobilityNetworkStatus>>(
            Result.failure(Exception("Not loaded")),
        )

    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow

    init {
        // initial load
        scope.launch { refreshStatus() }
    }

    override suspend fun refreshStatus() {
        val domainResult: Result<MobilityNetworkStatus> =
            runCatching {
                val dto =
                    dataSource.getMontreal().fold(
                        onSuccess = { result -> result },
                        onFailure = { exception -> throw exception },
                    )
                mobilityNetworkStatusMapper(dto)
            }
        _statusFlow.value = domainResult
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> =
        runCatching {
            val dto =
                dataSource.getList().fold(
                    onSuccess = { result -> result },
                    onFailure = { exception -> throw exception },
                )
            mobilityNetworkListMapper(dto)
        }
}
