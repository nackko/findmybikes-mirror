/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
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

    private val _currentMobilityNetworkDetailsFlow = MutableStateFlow<MobilityNetworkDetails?>(null)
    override val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    override fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails) {
        _currentMobilityNetworkDetailsFlow.value = mobilityNetworkDetails
    }

    override suspend fun getStatus(mobilityNetworkId: String?) {
        // always emit failure
        _statusFlow.value = Result.failure(exception)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkDetails>> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val status: MobilityNetworkStatus,
    private val networkList: List<MobilityNetworkDetails> = emptyList(),
    initialMobilityNetworkDetails: MobilityNetworkDetails? = null,
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow(Result.success(status))
    override val statusFlow: StateFlow<Result<MobilityNetworkStatus>> = _statusFlow.asStateFlow()

    private val _currentMobilityNetworkDetailsFlow = MutableStateFlow(initialMobilityNetworkDetails)
    override val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    override fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails) {
        _currentMobilityNetworkDetailsFlow.value = mobilityNetworkDetails
    }

    override suspend fun getStatus(mobilityNetworkId: String?) {
        // always emit success
        _statusFlow.value = Result.success(status)
    }

    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkDetails>> = Result.success(networkList)
}
