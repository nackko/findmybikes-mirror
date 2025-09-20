/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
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
        val mode: VehicleType,
    ) : TripLeg() {
        val duration: Duration
            get() = depart.coordinates.durationTo(to = arrival.coordinates, by = mode)
    }
}

@KoverExclude
data class Trip(
    val firstLeg: TripLeg = Undefined,
    val secondLeg: TripLeg = Undefined,
    val thirdLeg: TripLeg = Undefined,
) {
    val totalDuration: Duration
        get() =
            ((firstLeg as? TripLeg.Defined)?.duration ?: Duration.ZERO) +
                ((secondLeg as? TripLeg.Defined)?.duration ?: Duration.ZERO) +
                ((thirdLeg as? TripLeg.Defined)?.duration ?: Duration.ZERO)
}
