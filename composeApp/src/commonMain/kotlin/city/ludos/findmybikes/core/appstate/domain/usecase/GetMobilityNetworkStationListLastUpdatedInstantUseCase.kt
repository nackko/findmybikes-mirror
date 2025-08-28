/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class GetMobilityNetworkStationListLastUpdatedInstantUseCase(
    private val appStateRepository: AppStateRepositoryInterface,
) {
    operator fun invoke(): Flow<Instant?> = appStateRepository.mobilityNetworkStationListLastUpdated
}
