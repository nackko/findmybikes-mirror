/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomStart
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import city.ludos.findmybikes.core.design.component.ListContentHeaderIcon
import city.ludos.findmybikes.core.design.layout.Size
import city.ludos.findmybikes.feature.destinationsheet.ui.component.OverflowScrollText

@Composable
fun ListHeaderRow(
    durationIconPainter: Painter,
    durationIconContentDescription: String,
    availabilityIconPainter: Painter,
    availabilityIconContentDescription: String,
    nameText: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Center,
        ) {
            ListContentHeaderIcon(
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
            contentAlignment = BottomStart,
        ) {
            OverflowScrollText( // wrap in componeent
                text = nameText,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Box(
            modifier =
                Modifier
                    .weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.BottomCenter,
        ) {
            ListContentHeaderIcon(
                iconPainter = availabilityIconPainter,
                contentDescription = availabilityIconContentDescription,
                modifier =
                    Modifier
                        .size(Size.Medium.M)
                        .testTag(tag = LIST_HEADER_AVAILABILITY_ICON_TAG),
            )
        }
    }
}

internal const val LIST_HEADER_DURATION_ICON_TAG = "ListHeaderRow:durationIson"
internal const val LIST_HEADER_AVAILABILITY_ICON_TAG = "ListHeaderRow:availability"
