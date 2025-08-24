/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.StateFlow

class GetCurrentMobilityNetworkStationListFlowUseCase(
    private val repository: MobilityRepositoryInterface,
) {
    operator fun invoke(): StateFlow<Result<List<Station>>> = repository.currentMobilityNetworkStationListFlow
}
