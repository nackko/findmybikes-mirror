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

    override suspend fun refreshStatus() {
        // re‐emit the same failure on refresh
        _statusFlow.value = Result.failure(exception)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val network: MobilityNetworkStatus,
    private val networkList: List<MobilityNetworkLocation> = emptyList(),
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow(Result.success(network))
    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow.asStateFlow()

    override suspend fun refreshStatus() {
        // re‐emit the same success on refresh
        _statusFlow.value = Result.success(network)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.success(networkList)
}
