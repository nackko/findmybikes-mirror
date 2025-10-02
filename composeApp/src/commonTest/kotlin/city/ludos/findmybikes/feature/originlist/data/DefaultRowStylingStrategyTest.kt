/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.data

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.theme.Alpha
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundGreen
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundRed
import city.ludos.findmybikes.core.design.theme.Colors.selectedRowBackgroundYellow
import city.ludos.findmybikes.core.design.theme.Colors.unselectedRowBackgroundRed
import city.ludos.findmybikes.core.design.theme.Colors.unselectedRowBackgroundYellow
import city.ludos.findmybikes.core.domain.list.entity.AlphaValues.Companion.FULL_OPAQUE
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.list.data.DefaultRowStylingStrategy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class DefaultRowStylingStrategyTest {
    private val strategy = DefaultRowStylingStrategy()

    // Test color constants
    private val testSurface = Color(0xFF121212)
    private val testOnSurface = Color(0xFFFFFFFF)
    private val testInverseOnSurface = Color(0xFF000000)

    // Test data helpers
    private fun getTestParams(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean = false,
        isDarkMode: Boolean = false,
    ) = TestParams(
        availabilityLevel = availabilityLevel,
        isSelected = isSelected,
        isDarkMode = isDarkMode,
        surface = testSurface,
        onSurface = testOnSurface,
        inverseOnSurface = testInverseOnSurface,
    )

    // CRITICAL level tests
    @Test
    fun `critical level selected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = true, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundRed, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `critical level unselected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = false, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(unselectedRowBackgroundRed, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertNotEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha) // Should be reduced alpha
        assertNotEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertNotEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `critical level selected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = true, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundRed, result.backgroundColor)
        assertEquals(testInverseOnSurface, result.textColor)
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `critical level unselected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(testSurface, result.backgroundColor)
        assertEquals(selectedRowBackgroundRed, result.textColor)
        assertNotEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha) // Should be reduced alpha
        assertNotEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertNotEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    // LOW level tests
    @Test
    fun `low level selected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = true, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundYellow, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `low level unselected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = false, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(unselectedRowBackgroundYellow, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha) // LOW level has specific alpha pattern
        assertNotEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha) // Should be reduced
        assertNotEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha) // Should be reduced
    }

    @Test
    fun `low level selected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = true, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundYellow, result.backgroundColor)
        assertEquals(testInverseOnSurface, result.textColor)
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `low level unselected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(testSurface, result.backgroundColor)
        assertEquals(selectedRowBackgroundYellow, result.textColor)
        assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha) // LOW level pattern
        assertNotEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertNotEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    // HIGH level tests
    @Test
    fun `high level selected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.HIGH, isSelected = true, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundGreen, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `high level unselected light mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.HIGH, isSelected = false, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(Color.Transparent, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor)
        assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `high level selected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.HIGH, isSelected = true, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(selectedRowBackgroundGreen, result.backgroundColor)
        assertEquals(testInverseOnSurface, result.textColor) // Special case for HIGH + dark + selected
        assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    @Test
    fun `high level unselected dark mode returns correct styling`() {
        val params = getTestParams(AvailabilityLevel.HIGH, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        assertEquals(Color.Transparent, result.backgroundColor)
        assertEquals(testOnSurface, result.textColor) // HIGH level uses onSurface even in dark mode when unselected
        assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha)
        assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
    }

    // Alpha values specific tests
    @Test
    fun `critical level unselected has reduced alpha values`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = false, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        // All alpha values should be reduced for CRITICAL unselected
        assertEquals(result.durationAlpha, result.nameAlpha)
        assertEquals(result.nameAlpha, result.availabilityAlpha)
        assertNotEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha)
    }

    @Test
    fun `low level unselected has specific alpha pattern`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = false, isDarkMode = false)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        // LOW level has specific alpha pattern: duration=OPAQUE, name and availability reduced
        assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha)
        assertNotEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
        assertNotEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
        assertNotEquals(result.nameAlpha, result.availabilityAlpha) // Different values
    }

    @Test
    fun `selected state uses transparent duration and full opaque name & availability`() {
        val levels = listOf(AvailabilityLevel.CRITICAL, AvailabilityLevel.LOW, AvailabilityLevel.HIGH)

        levels.forEach { level ->
            val params = getTestParams(level, isSelected = true, isDarkMode = false)
            val result =
                strategy.getRowStyling(
                    params.availabilityLevel,
                    params.isSelected,
                    params.isDarkMode,
                    params.surface,
                    params.onSurface,
                    params.inverseOnSurface,
                )

            assertEquals(
                Alpha.TRANSPARENT,
                result.durationAlpha,
                "Level $level should have transparent duration alpha when selected",
            )
            assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha, "Level $level should have full opaque name alpha when selected")
            assertEquals(
                FULL_OPAQUE.availabilityAlpha,
                result.availabilityAlpha,
                "Level $level should have full opaque availability alpha when selected",
            )
        }
    }

    @Test
    fun `high level uses transparent duration when selected and full opaque when unselected`() {
        // selected
        run {
            val params = getTestParams(AvailabilityLevel.HIGH, isSelected = true, isDarkMode = false)
            val result =
                strategy.getRowStyling(
                    params.availabilityLevel,
                    params.isSelected,
                    params.isDarkMode,
                    params.surface,
                    params.onSurface,
                    params.inverseOnSurface,
                )
            assertEquals(Alpha.TRANSPARENT, result.durationAlpha)
            assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
            assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
        }
        // unselected
        run {
            val params = getTestParams(AvailabilityLevel.HIGH, isSelected = false, isDarkMode = false)
            val result =
                strategy.getRowStyling(
                    params.availabilityLevel,
                    params.isSelected,
                    params.isDarkMode,
                    params.surface,
                    params.onSurface,
                    params.inverseOnSurface,
                )
            assertEquals(FULL_OPAQUE.durationAlpha, result.durationAlpha)
            assertEquals(FULL_OPAQUE.nameAlpha, result.nameAlpha)
            assertEquals(FULL_OPAQUE.availabilityAlpha, result.availabilityAlpha)
        }
    }

    // Missing coverage tests for getLevelSelectedColor method
    @Test
    fun `dark mode unselected critical level uses correct text color`() {
        val params = getTestParams(AvailabilityLevel.CRITICAL, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        // This should trigger getLevelSelectedColor(CRITICAL) -> selectedRowBackgroundRed
        assertEquals(selectedRowBackgroundRed, result.textColor)
    }

    @Test
    fun `dark mode unselected low level uses correct text color`() {
        val params = getTestParams(AvailabilityLevel.LOW, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        // This should trigger getLevelSelectedColor(LOW) -> selectedRowBackgroundYellow
        assertEquals(selectedRowBackgroundYellow, result.textColor)
    }

    @Test
    fun `dark mode unselected high level uses correct text color`() {
        val params = getTestParams(AvailabilityLevel.HIGH, isSelected = false, isDarkMode = true)
        val result =
            strategy.getRowStyling(
                params.availabilityLevel,
                params.isSelected,
                params.isDarkMode,
                params.surface,
                params.onSurface,
                params.inverseOnSurface,
            )

        // HIGH level should use onSurface, not getLevelSelectedColor, but this covers the HIGH branch
        assertEquals(testOnSurface, result.textColor)
    }

    private data class TestParams(
        val availabilityLevel: AvailabilityLevel,
        val isSelected: Boolean,
        val isDarkMode: Boolean,
        val surface: Color,
        val onSurface: Color,
        val inverseOnSurface: Color,
    )
}
