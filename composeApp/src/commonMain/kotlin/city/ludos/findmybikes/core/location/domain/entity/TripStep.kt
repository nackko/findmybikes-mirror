/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates

@KoverExclude
sealed class TripStep(
    open val coordinates: Coordinates,
) {
    @KoverExclude
    data class OriginUser(
        override val coordinates: Coordinates,
    ) : TripStep(coordinates)

    @KoverExclude
    data class OriginStation(
        override val coordinates: Coordinates,
        val id: String,
        val name: String,
        val vehicleCount: Int,
    ) : TripStep(coordinates)

    @KoverExclude
    data class DestinationStation(
        override val coordinates: Coordinates,
        val id: String,
        val name: String,
        val slotCount: Int,
    ) : TripStep(coordinates)

    @KoverExclude
    data class Destination(
        override val coordinates: Coordinates,
        val name: String? = null,
        val address: Address? = null,
    ) : TripStep(coordinates)
}
