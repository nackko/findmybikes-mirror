/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow<Result<MobilityNetworkStatus>>(Result.failure(exception))
    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow.asStateFlow()

    private val _currentMobilityNetworkIdFlow = MutableStateFlow<String?>(null)
    override val currentMobilityNetworkIdFlow: StateFlow<String?> = _currentMobilityNetworkIdFlow.asStateFlow()

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
    }

    override suspend fun getStatus(mobilityNetworkId: String?) {
        // emit the failure regardless of input
        _statusFlow.value = Result.failure(exception)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val status: MobilityNetworkStatus,
    private val networkList: List<MobilityNetworkLocation> = emptyList(),
    initialMobilityNetworkId: String? = null,
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow(Result.success(status))
    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow.asStateFlow()

    private val _currentMobilityNetworkIdFlow = MutableStateFlow(initialMobilityNetworkId)
    override val currentMobilityNetworkIdFlow: StateFlow<String?> = _currentMobilityNetworkIdFlow.asStateFlow()

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
    }

    override suspend fun getStatus(mobilityNetworkId: String?) {
        // emit the stored success value regardless of input
        _statusFlow.value = Result.success(status)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.success(networkList)
}
