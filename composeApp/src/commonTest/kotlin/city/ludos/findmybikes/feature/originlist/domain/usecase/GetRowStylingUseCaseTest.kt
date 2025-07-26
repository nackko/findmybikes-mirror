/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.domain.usecase

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import kotlin.test.Test
import kotlin.test.assertEquals

private data class CapturedParams(
    val availabilityLevel: AvailabilityLevel,
    val isSelected: Boolean,
    val isDarkMode: Boolean,
    val surface: Color,
    val onSurface: Color,
    val inverseOnSurface: Color,
)

private class CapturingStrategy : RowStylingStrategy {
    lateinit var captured: CapturedParams

    override fun getRowStyling(
        availabilityLevel: AvailabilityLevel,
        isSelected: Boolean,
        isDarkMode: Boolean,
        surface: Color,
        onSurface: Color,
        inverseOnSurface: Color,
    ): RowStyling {
        captured =
            CapturedParams(
                availabilityLevel,
                isSelected,
                isDarkMode,
                surface,
                onSurface,
                inverseOnSurface,
            )
        // return a dummy RowStyling so we can assert it's returned unchanged
        return RowStyling(
            backgroundColor = surface,
            textColor = onSurface,
            durationAlpha = 0.1f,
            nameAlpha = 0.2f,
            availabilityAlpha = 0.3f,
        )
    }
}

class GetRowStylingUseCaseTest {
    private val surface = Color(10)
    private val onSurface = Color(20)
    private val inverseOnSurface = Color(30)

    @Test
    fun `counts 0 and 1 map to CRITICAL`() {
        val strategy = CapturingStrategy()
        val useCase = GetRowStylingUseCase(strategy)

        // test both bounds 0 and 1
        for (count in listOf(0, 1)) {
            val result =
                useCase(
                    availabilityCount = count,
                    isSelected = true,
                    isDarkMode = false,
                    surface = surface,
                    onSurface = onSurface,
                    inverseOnSurface = inverseOnSurface,
                )

            // should return the dummy styling
            assertEquals(surface, result.backgroundColor)
            assertEquals(onSurface, result.textColor)

            // verify we passed the right AvailabilityLevel and flags
            assertEquals(AvailabilityLevel.CRITICAL, strategy.captured.availabilityLevel)
            assertEquals(true, strategy.captured.isSelected)
            assertEquals(false, strategy.captured.isDarkMode)
            assertEquals(surface, strategy.captured.surface)
            assertEquals(onSurface, strategy.captured.onSurface)
            assertEquals(inverseOnSurface, strategy.captured.inverseOnSurface)
        }
    }

    @Test
    fun `counts 2 through 4 map to LOW`() {
        val strategy = CapturingStrategy()
        val useCase = GetRowStylingUseCase(strategy)

        for (count in 2..4) {
            val result =
                useCase(
                    availabilityCount = count,
                    isSelected = false,
                    isDarkMode = true,
                    surface = surface,
                    onSurface = onSurface,
                    inverseOnSurface = inverseOnSurface,
                )

            assertEquals(surface, result.backgroundColor)
            assertEquals(onSurface, result.textColor)

            assertEquals(AvailabilityLevel.LOW, strategy.captured.availabilityLevel)
            assertEquals(false, strategy.captured.isSelected)
            assertEquals(true, strategy.captured.isDarkMode)
        }
    }

    @Test
    fun `counts above 4 (and negatives) map to HIGH`() {
        val strategy = CapturingStrategy()
        val useCase = GetRowStylingUseCase(strategy)

        for (count in listOf(5, 10, -1)) {
            val result =
                useCase(
                    availabilityCount = count,
                    isSelected = false,
                    isDarkMode = false,
                    surface = surface,
                    onSurface = onSurface,
                    inverseOnSurface = inverseOnSurface,
                )

            assertEquals(surface, result.backgroundColor)
            assertEquals(onSurface, result.textColor)

            assertEquals(AvailabilityLevel.HIGH, strategy.captured.availabilityLevel)
            assertEquals(false, strategy.captured.isSelected)
            assertEquals(false, strategy.captured.isDarkMode)
        }
    }
}
