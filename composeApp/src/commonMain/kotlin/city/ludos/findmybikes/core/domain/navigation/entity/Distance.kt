/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.entity

import kotlin.jvm.JvmInline

@JvmInline
value class Distance(
    val meters: Double,
) {
    companion object {
        fun fromMeters(m: Double): Distance = Distance(meters = m)

        fun fromKilometers(km: Double): Distance = Distance(meters = km * 1_000)
    }

    val kilometres: Double
        get() = meters / 1_000
}
