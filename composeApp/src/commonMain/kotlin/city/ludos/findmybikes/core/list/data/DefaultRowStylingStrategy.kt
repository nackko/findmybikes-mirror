/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Alpha.FIFTY_PERCENT
import city.ludos.findmybikes.core.design.theme.Alpha.OPAQUE
import city.ludos.findmybikes.core.design.theme.Alpha.SIXTY_FIVE_PERCENT
import city.ludos.findmybikes.core.design.theme.Alpha.TWENTY_FIVE_PERCENT
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundGreen
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundRed
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundYellow
import city.ludos.findmybikes.core.design.theme.Colors.unselectedRowBackgroundRed
import city.ludos.findmybikes.core.design.theme.Colors.unselectedRowBackgroundYellow
import city.ludos.findmybikes.core.domain.list.entity.AlphaValues
import city.ludos.findmybikes.core.domain.list.entity.AlphaValues.Companion.FULL_OPAQUE
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.LOW
import city.ludos.findmybikes.core.domain.list.usecase.RowStyling
import city.ludos.findmybikes.core.domain.list.usecase.RowStylingStrategy

class DefaultRowStylingStrategy : RowStylingStrategy {
    override fun getRowStyling(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ): RowStyling {
        val backgroundColor = getBackgroundColor(availabilityLevel, isSelected, isDarkMode, surface)
        val textColor = getTextColor(availabilityLevel, isSelected, isDarkMode, onSurface, inverseOnSurface)
        val alphaValues = getAlphaValues(availabilityLevel, isSelected)

        return RowStyling(
            backgroundColor = backgroundColor,
            textColor = textColor,
            durationAlpha = if (isSelected) Alpha.TRANSPARENT else alphaValues.durationAlpha,
            nameAlpha = alphaValues.nameAlpha,
            availabilityAlpha = alphaValues.availabilityAlpha,
        )
    }

    private fun getBackgroundColor(
        level: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
    ): Color =
        when (level) {
            CRITICAL ->
                getColorForLevel(
                    isSelected = isSelected,
                    isDarkMode = isDarkMode,
                    selectedColor = selectedRowBackgroundRed,
                    unselectedLightColor = unselectedRowBackgroundRed,
                    surface = surface,
                )
            LOW ->
                getColorForLevel(
                    isSelected = isSelected,
                    isDarkMode = isDarkMode,
                    selectedColor = selectedRowBackgroundYellow,
                    unselectedLightColor = unselectedRowBackgroundYellow,
                    surface = surface,
                )
            HIGH -> if (isSelected) selectedRowBackgroundGreen else Transparent
        }

    private fun getColorForLevel(
        isSelected: Boolean,
        isDarkMode: Boolean,
        selectedColor: Color,
        unselectedLightColor: Color,
        surface: Color,
    ): Color =
        when {
            isSelected -> selectedColor
            isDarkMode -> surface
            else -> unselectedLightColor
        }

    private fun getTextColor(
        level: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        onSurface: Color,
        inverseOnSurface: Color,
    ): Color =
        when {
            level == HIGH -> if (isDarkMode && isSelected) inverseOnSurface else onSurface
            isDarkMode -> if (isSelected) inverseOnSurface else getLevelSelectedColor(level)
            else -> onSurface
        }

    private fun getLevelSelectedColor(level: AvailabilityLevel): Color =
        when (level) {
            CRITICAL -> selectedRowBackgroundRed
            LOW -> selectedRowBackgroundYellow
            HIGH -> selectedRowBackgroundGreen
        }

    private fun getAlphaValues(
        level: AvailabilityLevel,
        isSelected: Boolean,
    ): AlphaValues =
        when (level) {
            HIGH -> FULL_OPAQUE
            LOW ->
                if (isSelected) {
                    FULL_OPAQUE
                } else {
                    AlphaValues(
                        durationAlpha = OPAQUE,
                        nameAlpha = FIFTY_PERCENT,
                        availabilityAlpha = SIXTY_FIVE_PERCENT,
                    )
                }
            CRITICAL ->
                if (isSelected) {
                    FULL_OPAQUE
                } else {
                    AlphaValues(
                        durationAlpha = TWENTY_FIVE_PERCENT,
                        nameAlpha = TWENTY_FIVE_PERCENT,
                        availabilityAlpha = TWENTY_FIVE_PERCENT,
                    )
                }
        }
}
