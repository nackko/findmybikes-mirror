/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.domain.usecase

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel

fun interface RowStylingStrategy {
    fun getRowStyling(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ): RowStyling
}
