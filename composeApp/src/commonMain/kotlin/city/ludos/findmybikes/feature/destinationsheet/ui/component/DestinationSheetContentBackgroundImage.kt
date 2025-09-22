/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.destinationsheet.ui.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import city.ludos.findmybikes.core.design.graphic.Icons
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.heart_in_circle
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun DestinationSheetContentBackgroundImage(modifier: Modifier) {
    Image(
        painter = painterResource(resource = Icons.favoriteBackground),
        contentDescription = null,
        modifier =
            modifier
                .alpha(BACKGROUND_ALPHA),
    )
}

private const val BACKGROUND_ALPHA = 0.15f
