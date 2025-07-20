/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.entity

import kotlin.jvm.JvmInline
import kotlin.math.PI

@JvmInline
value class Angle(
    val degrees: Double,
) {
    companion object {
        fun fromDegrees(degrees: Double) = Angle(degrees = (degrees % 360 + 360) % 360)
    }

    val radians: Double
        get() = degrees * (PI / 180.0)
}
