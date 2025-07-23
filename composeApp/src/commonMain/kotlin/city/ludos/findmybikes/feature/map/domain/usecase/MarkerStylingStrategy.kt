/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.usecase

import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel

fun interface MarkerStylingStrategy {
    fun getMarkerStyling(
        isDarkTheme: Boolean,
        availabilityLevel: AvailabilityLevel,
    ): MarkerStyling
}
