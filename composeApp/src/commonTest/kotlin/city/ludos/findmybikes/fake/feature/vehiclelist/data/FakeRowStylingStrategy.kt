/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.vehiclelist.data

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Colors.primaryLight
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundRed
import city.ludos.findmybikes.feature.vehiclelist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStyling
import city.ludos.findmybikes.feature.vehiclelist.domain.usecase.RowStylingStrategy

internal class FakeRowStylingStrategy : RowStylingStrategy {
    val expectedResult =
        RowStyling(
            backgroundColor = selectedRowBackgroundRed,
            textColor = primaryLight,
            durationAlpha = OPAQUE,
            nameAlpha = OPAQUE,
            availabilityAlpha = OPAQUE,
        )

    override fun getRowStyling(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ): RowStyling = expectedResult
}
