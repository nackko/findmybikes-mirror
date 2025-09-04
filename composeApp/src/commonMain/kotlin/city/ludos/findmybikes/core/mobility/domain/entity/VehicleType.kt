/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.domain.navigation.entity.Speed
import city.ludos.findmybikes.core.domain.navigation.entity.Speed.Companion.fromKilometersPerHour

sealed class VehicleType(
    val averageUrbanSpeed: Speed,
) {
    object Legs : VehicleType(averageUrbanSpeed = fromKilometersPerHour(kmh = 3.5))

    object Bike : VehicleType(averageUrbanSpeed = fromKilometersPerHour(kmh = 10.0))

    object Ebike : VehicleType(averageUrbanSpeed = fromKilometersPerHour(kmh = 18.0))

    object Scooter : VehicleType(averageUrbanSpeed = fromKilometersPerHour(kmh = 10.0))

    data class Unknown(
        val rawValue: String,
    ) : VehicleType(averageUrbanSpeed = fromKilometersPerHour(kmh = 514.0))

    companion object {
        fun fromString(value: String?): VehicleType =
            when (value?.lowercase()) {
                "bike" -> Bike
                "ebike" -> Ebike
                "scooter" -> Scooter
                else -> Unknown(rawValue = value ?: "")
            }
    }
}
