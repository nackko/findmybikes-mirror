/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Size
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DestinationSheetTitle(modifier: Modifier = Modifier) {
    Image(
        painterResource(resource = Icons.Pin.Destination.default),
        contentDescription = null,
        modifier =
            modifier
                .size(Size.Medium.L),
    )
}
