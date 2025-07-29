/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.data

import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultTripOriginRecapStylingStrategyTest {
    private val strategy = DefaultTripOriginRecapStylingStrategy()

    @Test
    fun `getRecapStyling returns critical color for CRITICAL level`() {
        val styling = strategy.getRecapStyling(AvailabilityLevel.CRITICAL)
        assertEquals(
            Colors.tripOriginRecapAvailabilityCritical,
            styling.availabilityColor,
            "CRITICAL should map to tripOriginRecapAvailabilityCritical",
        )
    }

    @Test
    fun `getRecapStyling returns low color for LOW level`() {
        val styling = strategy.getRecapStyling(AvailabilityLevel.LOW)
        assertEquals(
            Colors.tripOriginRecapAvailabilityLow,
            styling.availabilityColor,
            "LOW should map to tripOriginRecapAvailabilityLow",
        )
    }

    @Test
    fun `getRecapStyling returns high color for HIGH level`() {
        val styling = strategy.getRecapStyling(AvailabilityLevel.HIGH)
        assertEquals(
            Colors.tripOriginRecapAvailabilityHigh,
            styling.availabilityColor,
            "HIGH should map to tripOriginRecapAvailabilityHigh",
        )
    }
}
