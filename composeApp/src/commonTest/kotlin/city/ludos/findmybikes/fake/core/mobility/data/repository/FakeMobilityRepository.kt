/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkStationListFlow =
        MutableStateFlow<Result<List<Station>>>(Result.failure(exception))
    override val currentMobilityNetworkStationListFlow: StateFlow<Result<List<Station>>> =
        _currentMobilityNetworkStationListFlow.asStateFlow()

    private val _currentMobilityNetworkDetailsFlow = MutableStateFlow<MobilityNetworkDetails?>(null)
    override val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    override fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails) {
        _currentMobilityNetworkDetailsFlow.value = mobilityNetworkDetails
    }

    override suspend fun refreshMobilityNetworkStationList(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ): Result<DataSource> {
        _currentMobilityNetworkStationListFlow.value = Result.failure(exception)
        return Result.failure(exception)
    }

    override suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val stationList: List<Station>,
    private val networkList: List<MobilityNetworkDetails> = emptyList(),
    initialMobilityNetworkDetails: MobilityNetworkDetails? = null,
    private val refreshOrigin: DataSource = DataSource.REMOTE,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkStationListFlow =
        MutableStateFlow(Result.success(stationList))
    override val currentMobilityNetworkStationListFlow: StateFlow<Result<List<Station>>> =
        _currentMobilityNetworkStationListFlow.asStateFlow()

    private val _currentMobilityNetworkDetailsFlow = MutableStateFlow(initialMobilityNetworkDetails)
    override val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    override fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails) {
        _currentMobilityNetworkDetailsFlow.value = mobilityNetworkDetails
    }

    override suspend fun refreshMobilityNetworkStationList(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ): Result<DataSource> {
        _currentMobilityNetworkStationListFlow.value = Result.success(stationList)
        return Result.success(refreshOrigin)
    }

    override suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>> = Result.success(networkList)
}
