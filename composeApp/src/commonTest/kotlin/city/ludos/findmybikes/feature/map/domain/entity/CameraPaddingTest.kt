/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class CameraPaddingTest {
    @Test
    fun `toDirectionalCameraPadding returns correct padding when left-to-right`() {
        val padding = CameraPadding(top = 1, bottom = 2, start = 3, end = 4)
        val directional = padding.toDirectionalCameraPadding(isLeftToRight = true)

        assertEquals(1, directional.top, "Top should be unchanged")
        assertEquals(2, directional.bottom, "Bottom should be unchanged")
        assertEquals(3, directional.left, "Left should map from start in LTR")
        assertEquals(4, directional.right, "Right should map from end in LTR")
    }

    @Test
    fun `toDirectionalCameraPadding returns correct padding when right-to-left`() {
        val padding = CameraPadding(top = 5, bottom = 6, start = 7, end = 8)
        val directional = padding.toDirectionalCameraPadding(isLeftToRight = false)

        assertEquals(5, directional.top, "Top should be unchanged")
        assertEquals(6, directional.bottom, "Bottom should be unchanged")
        assertEquals(8, directional.left, "Left should swap to end in RTL")
        assertEquals(7, directional.right, "Right should swap to start in RTL")
    }

    @Test
    fun `symmetric start and end produces same directional padding for both directions except left or right swapped`() {
        val padding = CameraPadding(top = 0, bottom = 0, start = 9, end = 9)
        val ltr = padding.toDirectionalCameraPadding(isLeftToRight = true)
        val rtl = padding.toDirectionalCameraPadding(isLeftToRight = false)

        assertEquals(ltr.top, rtl.top)
        assertEquals(ltr.bottom, rtl.bottom)
        // Since start == end, left/right are equal even after swapping
        assertEquals(ltr.left, rtl.left)
        assertEquals(ltr.right, rtl.right)
    }

    @Test
    fun `toDirectionalCameraPadding handles negative and zero values correctly`() {
        val padding = CameraPadding(top = 0, bottom = -1, start = -2, end = 0)

        val ltr = padding.toDirectionalCameraPadding(isLeftToRight = true)
        assertEquals(0, ltr.top)
        assertEquals(-1, ltr.bottom)
        assertEquals(-2, ltr.left)
        assertEquals(0, ltr.right)

        val rtl = padding.toDirectionalCameraPadding(isLeftToRight = false)
        assertEquals(0, rtl.top)
        assertEquals(-1, rtl.bottom)
        assertEquals(0, rtl.left)
        assertEquals(-2, rtl.right)
    }
}
