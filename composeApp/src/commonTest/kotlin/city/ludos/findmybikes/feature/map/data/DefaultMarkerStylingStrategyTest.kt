/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 26, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.data

import city.ludos.findmybikes.core.design.theme.Colors
import city.ludos.findmybikes.feature.map.view.toHex
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultMarkerStylingStrategyTest {
    private val strategy = DefaultMarkerStylingStrategy()

    @Test
    fun `critical level in dark theme uses dark-critical border and red fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = true,
                availabilityLevel = AvailabilityLevel.CRITICAL,
            )
        assertEquals(
            Colors.markerStrokeDarkCriticalAvailabilityDark.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillRed.toHex(),
            styling.fillColorHex,
        )
    }

    @Test
    fun `critical level in light theme uses light-critical border and red fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = false,
                availabilityLevel = AvailabilityLevel.CRITICAL,
            )
        assertEquals(
            Colors.markerStrokeDarkCriticalAvailabilityLight.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillRed.toHex(),
            styling.fillColorHex,
        )
    }

    @Test
    fun `low level in dark theme uses dark-low border and dark-yellow fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = true,
                availabilityLevel = AvailabilityLevel.LOW,
            )
        assertEquals(
            Colors.markerStrokeLowAvailabilityDark.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillYellowDark.toHex(),
            styling.fillColorHex,
        )
    }

    @Test
    fun `low level in light theme uses light-low border and light-yellow fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = false,
                availabilityLevel = AvailabilityLevel.LOW,
            )
        assertEquals(
            Colors.markerStrokeLowAvailabilityLight.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillYellowLight.toHex(),
            styling.fillColorHex,
        )
    }

    @Test
    fun `high level in dark theme uses dark-high border and green fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = true,
                availabilityLevel = AvailabilityLevel.HIGH,
            )
        assertEquals(
            Colors.markerStrokeHighAvailabilityDark.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillGreen.toHex(),
            styling.fillColorHex,
        )
    }

    @Test
    fun `high level in light theme uses light-high border and green fill`() {
        val styling =
            strategy.getMarkerStyling(
                isDarkTheme = false,
                availabilityLevel = AvailabilityLevel.HIGH,
            )
        assertEquals(
            Colors.markerStrokeHighAvailabilityLight.toHex(),
            styling.borderColorHex,
        )
        assertEquals(
            Colors.markerFillGreen.toHex(),
            styling.fillColorHex,
        )
    }
}
