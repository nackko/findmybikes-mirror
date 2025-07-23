/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.usecase

import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.LOW

data class MarkerStyling(
    val borderColorHex: String,
    val fillColorHex: String,
)

class GetMarkerStylingUseCase(
    private val stylingStrategy: MarkerStylingStrategy,
) {
    operator fun invoke(
        isDarkTheme: Boolean,
        availabilityCount: Int,
    ): MarkerStyling =
        stylingStrategy.getMarkerStyling(
            isDarkTheme = isDarkTheme,
            availabilityLevel = getAvailabilityLevel(availabilityCount),
        )

    private fun getAvailabilityLevel(count: Int): AvailabilityLevel =
        // put that somewhere where it is share
        when (count) {
            in 0..CRITICAL_LEVEL_VEHICLE_COUNT_UPPER_BOUND -> CRITICAL
            in LOW_LEVEL_VEHICLE_COUNT_LOWER_BOUND..LOW_LEVEL_VEHICLE_COUNT_UPPER_BOUND -> LOW
            else -> HIGH
        }
}

const val CRITICAL_LEVEL_VEHICLE_COUNT_UPPER_BOUND = 1
private const val LOW_LEVEL_VEHICLE_COUNT_LOWER_BOUND = 2
private const val LOW_LEVEL_VEHICLE_COUNT_UPPER_BOUND = 4
