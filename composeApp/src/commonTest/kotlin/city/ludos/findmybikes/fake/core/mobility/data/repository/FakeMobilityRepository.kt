/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    override suspend fun getMontreal(): Result<MobilityNetwork> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val network: MobilityNetwork,
) : MobilityRepositoryInterface {
    override suspend fun getMontreal(): Result<MobilityNetwork> = Result.success(network)
}
