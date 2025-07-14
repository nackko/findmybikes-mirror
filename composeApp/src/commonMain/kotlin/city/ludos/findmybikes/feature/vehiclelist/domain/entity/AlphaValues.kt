/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE

@KoverExclude
data class AlphaValues(
    val durationAlpha: Float,
    val nameAlpha: Float,
    val availabilityAlpha: Float,
) {
    companion object Companion {
        val FULL_OPAQUE =
            AlphaValues(
                durationAlpha = OPAQUE,
                nameAlpha = OPAQUE,
                availabilityAlpha = OPAQUE,
            )
    }
}
