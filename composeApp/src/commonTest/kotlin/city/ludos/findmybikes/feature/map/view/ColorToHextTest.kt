/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorToHexTest {
    @Test
    fun `black maps to #000000`() {
        assertEquals("#000000", Color(0f, 0f, 0f).toHex())
    }

    @Test
    fun `white maps to #FFFFFF`() {
        assertEquals("#FFFFFF", Color(1f, 1f, 1f).toHex())
    }

    @Test
    fun `primary colors map correctly`() {
        assertEquals("#FF0000", Color(red = 1f, green = 0f, blue = 0f).toHex(), "Red")
        assertEquals("#00FF00", Color(red = 0f, green = 1f, blue = 0f).toHex(), "Green")
        assertEquals("#0000FF", Color(red = 0f, green = 0f, blue = 1f).toHex(), "Blue")
    }

    @Test
    fun `mid values round and convert properly`() {
        // 0.5 * 255 = 127.5 -> 128 -> 80
        // 0.25 * 255 = 63.75 -> 64 -> 40
        // 0.75 * 255 = 191.25 -> 191 -> BF
        val c = Color(red = 0.5f, green = 0.25f, blue = 0.75f)
        assertEquals("#8040BF", c.toHex())
    }

    @Test
    fun `values outside 0 1 get clamped`() {
        // red > 1 -> 255 -> FF
        // green < 0 -> 0   -> 00
        // blue = 0 -> 0    -> 00
        val c = Color(red = 1.5f, green = -0.1f, blue = 0f)
        assertEquals("#FF0000", c.toHex())
    }
}
