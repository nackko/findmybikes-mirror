/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.originlist.ui.component.DURATION_COLUMN_WIDTH_PERCENTAGE
import city.ludos.findmybikes.feature.originlist.ui.component.NAME_COLUMN_WIDTH_PERCENTAGE
import city.ludos.findmybikes.feature.originlist.ui.component.VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE

@Composable
fun ListHeaderRow(
    durationIconPainter: Painter,
    durationIconContentDescription: String,
    availabilityText: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Center,
        ) {
            ListContentHeaderDuration(
                iconPainter = durationIconPainter,
                contentDescription = durationIconContentDescription,
                modifier =
                    Modifier
                        .testTag(tag = LIST_HEADER_DURATION_ICON_TAG),
            )
        }
        Box(
            modifier =
                Modifier
                    .weight(NAME_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Center,
        ) {
            // Empty for header
        }
        Box(
            modifier =
                Modifier
                    .weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Center,
        ) {
            ListContentHeaderAvailability(
                text = availabilityText,
                modifier =
                    Modifier
                        .testTag(tag = LIST_HEADER_AVAILABILITY_TAG),
            )
        }
    }
}

internal const val LIST_HEADER_DURATION_ICON_TAG = "ListHeaderRow:durationIson"
internal const val LIST_HEADER_AVAILABILITY_TAG = "ListHeaderRow:availability"
