/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

@Composable
internal fun TripRecapDetailRow(
    startIconPainter: Painter,
    startIconContentDescription: String?,
    directionsIconPainter: Painter,
    endIconPainter: Painter,
    endIconContentDescription: String?,
    durationString: String,
    onDirectionsClick: () -> Unit,
    directionsButtonContentDescription: String,
    isDurationStringBold: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = CenterVertically,
        modifier =
            modifier
                .wrapContentWidth(),
    ) {
        TripRecapRowIcon(
            painter = startIconPainter,
            contentDescription = startIconContentDescription,
            isNegativeXOffset = false,
        )

        TripRecapDirectionsButton(
            onClick = onDirectionsClick,
            iconPainter = directionsIconPainter,
            contentDescription = directionsButtonContentDescription,
        )

        TripRecapRowIcon(
            painter = endIconPainter,
            isNegativeXOffset = true,
            contentDescription = endIconContentDescription,
        )

        TripRecapRowDurationText(
            text = durationString,
            isBold = isDurationStringBold,
        )
    }
}
