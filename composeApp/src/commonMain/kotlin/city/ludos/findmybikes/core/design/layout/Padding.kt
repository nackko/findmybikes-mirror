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
object Padding {
    val none = 0.dp

    @KoverExclude
    object Small {
        val Xxxxs = 1.dp
        val Xxxs = 2.dp
        val Xxs = 4.dp
        val Xs = 6.dp
        val S = 8.dp
        val M = 12.dp
        val L = 16.dp
    }

    @KoverExclude
    object Medium {
        val S = 24.dp
        val M = 32.dp
        val L = 48.dp
    }

    @KoverExclude
    object Large {
        val S = 64.dp
        val M = 88.dp
        val L = 120.dp
    }
}

expect object CameraPadding {
    val topMapLibreLogo: Int
    val startMin: Int
    val bottomMin: Int
    val endMin: Int
    val endTripRecap: Int
}
