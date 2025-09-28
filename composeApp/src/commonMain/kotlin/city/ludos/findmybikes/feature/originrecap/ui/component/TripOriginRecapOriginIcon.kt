/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Size.Medium
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.trip_origin_recap_icon_content_description
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TripOriginRecapOriginIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(resource = Icons.Pin.Origin.default),
        contentDescription = stringResource(resource = Res.string.trip_origin_recap_icon_content_description),
        modifier =
            modifier
                .size(Medium.M),
    )
}
