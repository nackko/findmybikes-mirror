/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.data

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.theme.Colors.markerFillGreen
import city.ludos.findmybikes.core.design.theme.Colors.markerFillRed
import city.ludos.findmybikes.core.design.theme.Colors.markerFillYellowDark
import city.ludos.findmybikes.core.design.theme.Colors.markerFillYellowLight
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeDarkCriticalAvailabilityDark
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeDarkCriticalAvailabilityLight
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeHighAvailabilityDark
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeHighAvailabilityLight
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeLowAvailabilityDark
import city.ludos.findmybikes.core.design.theme.Colors.markerStrokeLowAvailabilityLight
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStyling
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStylingStrategy
import city.ludos.findmybikes.feature.map.view.toHex
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.LOW

class DefaultMarkerStylingStrategy : MarkerStylingStrategy {
    override fun getMarkerStyling(
        isDarkTheme: Boolean,
        availabilityLevel: AvailabilityLevel,
    ): MarkerStyling =
        MarkerStyling(
            borderColorHex = getBorderColor(isDarkTheme = isDarkTheme, level = availabilityLevel).toHex(),
            fillColorHex = getFillColor(isDarkTheme = isDarkTheme, level = availabilityLevel).toHex(),
        )

    private fun getBorderColor(
        isDarkTheme: Boolean,
        level: AvailabilityLevel,
    ): Color =
        when (level) {
            CRITICAL ->
                if (isDarkTheme) {
                    markerStrokeDarkCriticalAvailabilityDark
                } else {
                    markerStrokeDarkCriticalAvailabilityLight
                }
            LOW ->
                if (isDarkTheme) {
                    markerStrokeLowAvailabilityDark
                } else {
                    markerStrokeLowAvailabilityLight
                }
            HIGH ->
                if (isDarkTheme) {
                    markerStrokeHighAvailabilityDark
                } else {
                    markerStrokeHighAvailabilityLight
                }
        }

    private fun getFillColor(
        isDarkTheme: Boolean,
        level: AvailabilityLevel,
    ): Color =
        when (level) {
            CRITICAL -> markerFillRed
            LOW -> if (isDarkTheme) markerFillYellowDark else markerFillYellowLight
            HIGH -> markerFillGreen
        }
}
