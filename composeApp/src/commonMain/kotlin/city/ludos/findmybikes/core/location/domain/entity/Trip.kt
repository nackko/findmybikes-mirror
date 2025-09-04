/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Undefined
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.Duration

@KoverExclude
sealed class TripLeg {
    @KoverExclude
    data object Undefined : TripLeg()

    @KoverExclude
    data class Defined(
        val depart: TripStep,
        val arrival: TripStep,
        val duration: Duration,
        val mode: VehicleType,
    ) : TripLeg()
}

@KoverExclude
data class Trip(
    val firstLeg: TripLeg = Undefined,
    val secondLeg: TripLeg = Undefined,
    val thirdLeg: TripLeg = Undefined,
    val totalDuration: Duration = Duration.ZERO,
)
