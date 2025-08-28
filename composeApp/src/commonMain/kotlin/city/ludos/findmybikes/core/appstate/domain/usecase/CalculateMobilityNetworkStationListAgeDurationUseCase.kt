/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class CalculateMobilityNetworkStationListAgeDurationUseCase(
    private val clock: Clock = Clock.System,
) {
    operator fun invoke(updatedAt: Instant?): Duration? =
        updatedAt?.let { updatedAtInstant ->
            val duration: Duration = clock.now() - updatedAtInstant
            if (duration < Duration.ZERO) Duration.ZERO else duration
        }
}
