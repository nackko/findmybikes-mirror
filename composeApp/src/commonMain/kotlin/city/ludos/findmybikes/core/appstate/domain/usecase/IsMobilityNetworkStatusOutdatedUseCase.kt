/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.BuildKonfig
import kotlin.time.Duration.Companion.minutes
import kotlin.time.ExperimentalTime

class IsMobilityNetworkStatusOutdatedUseCase(
    private val getMobilityNetworkStationListAgeDurationUseCase: GetMobilityNetworkStationListAgeDurationUseCase,
) {
    @OptIn(ExperimentalTime::class)
    suspend operator fun invoke(): Boolean =
        getMobilityNetworkStationListAgeDurationUseCase()?.let { age ->
            age >= BuildKonfig.MOBILITY_NETWORK_STATUS_TTL_MINUTES.minutes
        } ?: true
}
