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
    }
}
