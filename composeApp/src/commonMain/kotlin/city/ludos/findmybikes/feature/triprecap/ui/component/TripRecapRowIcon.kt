/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import city.ludos.findmybikes.core.design.layout.Offset
import city.ludos.findmybikes.core.design.layout.Size

@Composable
fun TripRecapRowIcon(
    painter: Painter,
    contentDescription: String?,
    isNegativeXOffset: Boolean,
    modifier: Modifier = Modifier,
) {
    val xOffset =
        if (isNegativeXOffset) {
            -(Offset.Small.M)
        } else {
            Offset.Small.M
        }

    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier =
            modifier
                .offset(y = Offset.Small.L)
                .offset(x = xOffset)
                .size(Size.Medium.S),
    )
}
