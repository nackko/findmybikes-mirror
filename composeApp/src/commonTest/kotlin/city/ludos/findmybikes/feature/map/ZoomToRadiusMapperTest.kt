/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map

import kotlin.test.Test
import kotlin.test.assertEquals

class MapRangeExtensionsTest {
    private val zoomRange = MAX_ZOOM_OUT..MAX_ZOOM_IN
    private val radiusRange = MIN_RADIUS..MAX_RADIUS

    // Using a Double delta because JUnit 5's assertEquals for floating point uses Double
    private val delta = 1e-6

    @Test
    fun `map at minimum zoom returns minimum radius`() {
        val result = zoomRange.map(MAX_ZOOM_OUT, radiusRange)
        assertEquals(
            MIN_RADIUS.toDouble(),
            result.toDouble(),
            delta,
            "At zoom = MAX_ZOOM_OUT, radius should be MIN_RADIUS",
        )
    }

    @Test
    fun `map at maximum zoom returns maximum radius`() {
        val result = zoomRange.map(MAX_ZOOM_IN, radiusRange)
        assertEquals(
            MAX_RADIUS.toDouble(),
            result.toDouble(),
            delta,
            "At zoom = MAX_ZOOM_IN, radius should be MAX_RADIUS",
        )
    }

    @Test
    fun `map at midpoint zoom returns midpoint radius`() {
        val midZoom = (MAX_ZOOM_OUT + MAX_ZOOM_IN) / 2f
        val expectedMid = ((MIN_RADIUS + MAX_RADIUS) / 2f).toDouble()
        val result = zoomRange.map(midZoom, radiusRange)
        assertEquals(
            expectedMid,
            result.toDouble(),
            delta,
            "At midpoint zoom, radius should be the midpoint",
        )
    }

    @Test
    fun `map below range extrapolates correctly`() {
        val belowZoom = MAX_ZOOM_OUT - 1f
        val expected =
            (
                (belowZoom - MAX_ZOOM_OUT) *
                    (MAX_RADIUS - MIN_RADIUS) /
                    (MAX_ZOOM_IN - MAX_ZOOM_OUT) +
                    MIN_RADIUS
            ).toDouble()

        val result = zoomRange.map(belowZoom, radiusRange)
        assertEquals(
            expected,
            result.toDouble(),
            delta,
            "Below zoom range should extrapolate below MIN_RADIUS",
        )
    }
}
