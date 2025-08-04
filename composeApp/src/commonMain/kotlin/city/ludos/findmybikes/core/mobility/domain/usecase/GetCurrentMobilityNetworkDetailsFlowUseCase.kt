/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.StateFlow

class GetCurrentMobilityNetworkDetailsFlowUseCase(
    private val repository: MobilityRepositoryInterface,
) {
    operator fun invoke(): StateFlow<MobilityNetworkDetails?> = repository.currentMobilityNetworkDetailsFlow
}
