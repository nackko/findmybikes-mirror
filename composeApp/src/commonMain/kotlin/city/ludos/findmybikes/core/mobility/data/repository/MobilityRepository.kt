/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.domain.MobilityNetworkException
import city.ludos.findmybikes.core.domain.MobilityNetworkException.NullId
import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MobilityRepository(
    private val dataSource: MobilityDataSource,
    private val mobilityNetworkStatusMapper: (
        MobilityNetworkStatusResponseDto,
    ) -> MobilityNetworkStatus = { responseDto -> responseDto.toDomain() },
    private val mobilityNetworkListMapper: (
        MobilityNetworkListResponseDto,
    ) -> List<MobilityNetworkLocation> = { responseDto -> responseDto.toDomain() },
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkIdFlow =
        MutableStateFlow<String?>(null)

    override val currentMobilityNetworkIdFlow: StateFlow<String?> = _currentMobilityNetworkIdFlow

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
    }

    private val _statusFlow =
        MutableStateFlow<Result<MobilityNetworkStatus>>(
            Result.failure(MobilityNetworkException.NotLoaded),
        )

    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow

    override suspend fun getStatus(mobilityNetworkId: String?) {
        val domainResult: Result<MobilityNetworkStatus> =
            runCatching {
                mobilityNetworkId?.let { networkId ->
                    val dto =
                        dataSource.getStatus(networkId = mobilityNetworkId).fold(
                            onSuccess = { result -> result },
                            onFailure = { exception -> throw exception },
                        )
                    mobilityNetworkStatusMapper(dto)
                } ?: throw NullId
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
