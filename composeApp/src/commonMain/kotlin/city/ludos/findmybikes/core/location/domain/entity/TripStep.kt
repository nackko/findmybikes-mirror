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
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadDisplayString

@KoverExclude
sealed class TripStep {
    abstract val coordinates: Coordinates

    @KoverExclude
    data class Origin(
        override val coordinates: Coordinates,
    ) : TripStep()

    @KoverExclude
    data class OriginStationStep(
        override val coordinates: Coordinates,
        val id: String,
        val name: String,
    ) : TripStep()

    @KoverExclude
    data class DestinationStationStep(
        override val coordinates: Coordinates,
        val id: String,
        val name: String,
    ) : TripStep()

    @KoverExclude
    sealed class Destination : TripStep() {
        abstract override val coordinates: Coordinates
        abstract val name: String

        @KoverExclude
        data class DestinationStation(
            override val coordinates: Coordinates,
            override val name: String,
            val stationId: String,
        ) : Destination()

        @KoverExclude
        data class DestinationPlace(
            override val coordinates: Coordinates,
            override val name: String,
            val address: Address?,
        ) : Destination()

        @KoverExclude
        data class DestinationAddress(
            override val coordinates: Coordinates,
            val address: Address,
        ) : Destination() {
            override val name
                get() = address.toHouseNumberAndRoadDisplayString()
        }
    }
}
