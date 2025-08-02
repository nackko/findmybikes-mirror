/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 12, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.layout

import androidx.compose.ui.unit.dp
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
object Offset {
    @KoverExclude
    object Small {
        val S = 6.dp
        val M = 8.dp
        val L = 9.dp
    }

    @KoverExclude
    object Medium {
        val S = 24.dp
    }
}
