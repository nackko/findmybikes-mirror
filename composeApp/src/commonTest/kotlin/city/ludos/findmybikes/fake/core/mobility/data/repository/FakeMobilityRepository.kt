/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow<Result<MobilityNetwork>>(Result.failure(exception))
    override val statusFlow: StateFlow<Result<MobilityNetwork>> = _statusFlow.asStateFlow()

    override suspend fun refreshStatus() {
        // re‐emit the same failure on refresh
        _statusFlow.value = Result.failure(exception)
    }
}

internal class FakeSuccessMobilityRepository(
    private val network: MobilityNetwork,
) : MobilityRepositoryInterface {
    private val _statusFlow = MutableStateFlow<Result<MobilityNetwork>>(Result.success(network))
    override val statusFlow: StateFlow<Result<MobilityNetwork>> = _statusFlow.asStateFlow()

    override suspend fun refreshStatus() {
        // re‐emit the same success on refresh
        _statusFlow.value = Result.success(network)
    }
}
