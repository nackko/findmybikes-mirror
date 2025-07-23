/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.view

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

fun Color.toHex(): String {
    // helper: 0f..1f → 0..255 → two‑digit hex
    fun Float.toHex(): String =
        (this * 255)
            .roundToInt()
            .coerceIn(0, 255)
            .toString(16)
            .padStart(2, '0')
            .uppercase()

    return "#${red.toHex()}${green.toHex()}${blue.toHex()}"
}
