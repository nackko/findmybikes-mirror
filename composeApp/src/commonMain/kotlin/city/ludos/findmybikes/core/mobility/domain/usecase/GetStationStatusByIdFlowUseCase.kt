/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 18, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.Flow

class GetStationStatusByIdFlowUseCase(
    private val repository: MobilityRepositoryInterface,
) {
    operator fun invoke(stationId: String): Flow<Station?> =
        repository.getStationStatusById(
            stationId = stationId,
        )
}
