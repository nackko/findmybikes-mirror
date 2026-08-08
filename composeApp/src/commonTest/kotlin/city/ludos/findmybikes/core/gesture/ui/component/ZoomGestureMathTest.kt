/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2025 by nackko.
 */

package city.ludos.findmybikes.core.gesture.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ZoomGestureMathTest {
    @Test
    fun `doubling ratio scrolls one detent toward the first station`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = 2f,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = -DETENT_SIZE_PX, actual = scrollDelta, absoluteTolerance = TOLERANCE)
    }

    @Test
    fun `halving ratio scrolls one detent away from the first station`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = 0.5f,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = DETENT_SIZE_PX, actual = scrollDelta, absoluteTolerance = TOLERANCE)
    }

    @Test
    fun `identity ratio produces no scroll`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = 1f,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = 0f, actual = scrollDelta)
    }

    @Test
    fun `zero ratio produces no scroll`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = 0f,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = 0f, actual = scrollDelta)
    }

    @Test
    fun `negative ratio produces no scroll`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = -1.5f,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = 0f, actual = scrollDelta)
    }

    @Test
    fun `NaN ratio produces no scroll`() {
        val scrollDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = Float.NaN,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = 0f, actual = scrollDelta)
    }

    @Test
    fun `spreading always scrolls toward the first station and pinching away from it`() {
        val spreadingRatioList = listOf(1.001f, 1.1f, 1.5f, 3f, 10f)
        val pinchingRatioList = listOf(0.999f, 0.9f, 0.66f, 0.33f, 0.1f)

        spreadingRatioList.forEach { spreadingRatio ->
            val scrollDelta =
                ZoomGestureMath.scrollDeltaFromRatio(
                    zoomRatio = spreadingRatio,
                    detentSizePx = DETENT_SIZE_PX,
                )
            assertTrue(scrollDelta < 0f, "ratio $spreadingRatio should scroll negatively, was $scrollDelta")
        }

        pinchingRatioList.forEach { pinchingRatio ->
            val scrollDelta =
                ZoomGestureMath.scrollDeltaFromRatio(
                    zoomRatio = pinchingRatio,
                    detentSizePx = DETENT_SIZE_PX,
                )
            assertTrue(scrollDelta > 0f, "ratio $pinchingRatio should scroll positively, was $scrollDelta")
        }
    }

    @Test
    fun `per-event deltas sum to the delta of the cumulative ratio`() {
        val perEventRatioList = listOf(1.1f, 1.2f, 0.95f, 1.3f, 0.9f)
        val cumulativeRatio = perEventRatioList.reduce { accumulated, ratio -> accumulated * ratio }

        val summedDelta =
            perEventRatioList
                .map { ratio ->
                    ZoomGestureMath.scrollDeltaFromRatio(
                        zoomRatio = ratio,
                        detentSizePx = DETENT_SIZE_PX,
                    )
                }.sum()
        val cumulativeDelta =
            ZoomGestureMath.scrollDeltaFromRatio(
                zoomRatio = cumulativeRatio,
                detentSizePx = DETENT_SIZE_PX,
            )

        assertEquals(expected = cumulativeDelta, actual = summedDelta, absoluteTolerance = TOLERANCE)
    }
}

private const val DETENT_SIZE_PX = 174f
private const val TOLERANCE = 0.001f
