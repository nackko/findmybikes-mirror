/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.entity

import kotlin.jvm.JvmInline

@JvmInline
value class Speed(
    val kilometersPerHour: Double,
) {
    companion object {
        /** Create from km/h directly */
        fun fromKilometersPerHour(kmh: Double): Speed = Speed(kmh)

        /** Create from m/s (1 m/s = 3.6 km/h) */
        fun fromMetersPerSecond(mps: Double): Speed = Speed(mps * 3.6)
    }

    /** Convert stored km/h → m/s (km/h ÷ 3.6) */
    val metersPerSecond: Double
        get() = kilometersPerHour / 3.6
}
