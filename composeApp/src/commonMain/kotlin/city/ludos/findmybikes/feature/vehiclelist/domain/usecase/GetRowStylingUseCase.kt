/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.domain.usecase

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.feature.vehiclelist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.vehiclelist.domain.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.feature.vehiclelist.domain.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.feature.vehiclelist.domain.entity.AvailabilityLevel.LOW

internal typealias IsSelected = Boolean
internal typealias IsDarkMode = Boolean
internal typealias Surface = Color
internal typealias OnSurface = Color
internal typealias InverseOnSurface = Color
internal typealias AvailabilityCount = Int

data class RowStyling(
    val backgroundColor: Color,
    val textColor: Color,
    val durationAlpha: Float,
    val nameAlpha: Float,
    val availabilityAlpha: Float,
)

class GetRowStylingUseCase(
    private val stylingStrategy: RowStylingStrategy,
) {
    operator fun invoke(
        availabilityCount: Int,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ): RowStyling {
        val availabilityLevel = getAvailabilityLevel(availabilityCount)
        return stylingStrategy.getRowStyling(
            availabilityLevel = availabilityLevel,
            isSelected = isSelected,
            isDarkMode = isDarkMode,
            surface = surface,
            onSurface = onSurface,
            inverseOnSurface = inverseOnSurface,
        )
    }

    private fun getAvailabilityLevel(count: Int): AvailabilityLevel =
        when (count) {
            in 0..CRITICAL_LEVEL_VEHICLE_COUNT_UPPER_BOUND -> CRITICAL
            in LOW_LEVEL_VEHICLE_COUNT_LOWER_BOUND..LOW_LEVEL_VEHICLE_COUNT_UPPER_BOUND -> LOW
            else -> HIGH
        }
}

private const val CRITICAL_LEVEL_VEHICLE_COUNT_UPPER_BOUND = 1
private const val LOW_LEVEL_VEHICLE_COUNT_LOWER_BOUND = 2
private const val LOW_LEVEL_VEHICLE_COUNT_UPPER_BOUND = 4
