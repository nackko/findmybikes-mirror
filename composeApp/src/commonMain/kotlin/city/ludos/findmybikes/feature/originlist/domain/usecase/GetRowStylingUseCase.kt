/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.domain.usecase

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel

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
    ): RowStyling =
        stylingStrategy.getRowStyling(
            availabilityLevel = availabilityCount.toAvailabilityLevel(),
            isSelected = isSelected,
            isDarkMode = isDarkMode,
            surface = surface,
            onSurface = onSurface,
            inverseOnSurface = inverseOnSurface,
        )
}
