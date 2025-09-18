/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class GetMobilityNetworkStationListAgeDurationUseCase(
    private val clock: Clock = Clock.System,
    private val appStateRepository: AppStateRepositoryInterface,
) {
    suspend operator fun invoke(): Duration? =
        appStateRepository.mobilityNetworkStationListLastUpdated
            .map { updatedAtInstant ->
                updatedAtInstant?.let {
                    val duration: Duration = clock.now() - updatedAtInstant
                    if (duration < Duration.ZERO) Duration.ZERO else duration
                }
            }.first()
}
