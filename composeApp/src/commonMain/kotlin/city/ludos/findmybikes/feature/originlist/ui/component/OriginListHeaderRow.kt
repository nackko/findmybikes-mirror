/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.availability_count
import findmybikes.composeapp.generated.resources.walk_duration_header_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OriginListHeaderRow(modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .weight(DURATION_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            OriginListContentHeaderDuration(
                iconPainter = painterResource(resource = Icons.walk),
                contentDescription = stringResource(resource = Res.string.walk_duration_header_content_description),
                modifier =
                    Modifier
                        .testTag(tag = WALK_ICON_TAG),
            )
        }
        Box(
            modifier = Modifier.weight(NAME_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            // Empty for header
        }
        Box(
            modifier = Modifier.weight(VEHICLE_COUNT_COLUMN_WIDTH_PERCENTAGE),
            contentAlignment = Alignment.Center,
        ) {
            OriginListContentHeaderAvailability(
                text = stringResource(resource = Res.string.availability_count),
                modifier =
                    Modifier
                        .testTag(tag = VEHICLE_COUNT_HEADER_TAG),
            )
        }
    }
}
