/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

sealed class VehicleType {
    object Bike : VehicleType()

    object Ebike : VehicleType()

    object Scooter : VehicleType()

    data class Unknown(
        val rawValue: String,
    ) : VehicleType()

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
