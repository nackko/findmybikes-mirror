/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.domain

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.fake.feature.triporigin.data.fakeTripOriginRecapStylingStrategy
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originrecap.domain.usecase.GetTripOriginRecapStylingUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class GetTripOriginRecapStylingUseCaseTest {
    private val colorMap =
        mapOf(
            AvailabilityLevel.CRITICAL to Color(0xFF0000), // red
            AvailabilityLevel.LOW to Color(0x00FF00), // green
            AvailabilityLevel.HIGH to Color(0x0000FF), // blue
        )

    private val useCase = GetTripOriginRecapStylingUseCase(stylingStrategy = fakeTripOriginRecapStylingStrategy(colorMap))

    @Test
    fun `invoke returns styling matching fake strategy for CRITICAL`() {
        val styling = useCase(AvailabilityLevel.CRITICAL)
        assertEquals(colorMap[AvailabilityLevel.CRITICAL], styling.availabilityColor)
    }

    @Test
    fun `invoke returns styling matching fake strategy for LOW`() {
        val styling = useCase(AvailabilityLevel.LOW)
        assertEquals(colorMap[AvailabilityLevel.LOW], styling.availabilityColor)
    }

    @Test
    fun `invoke returns styling matching fake strategy for HIGH`() {
        val styling = useCase(AvailabilityLevel.HIGH)
        assertEquals(colorMap[AvailabilityLevel.HIGH], styling.availabilityColor)
    }
}
