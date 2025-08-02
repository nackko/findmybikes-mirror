/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

@Composable
internal fun OriginListContentHeaderDuration(
    iconPainter: Painter,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = iconPainter,
        contentDescription = contentDescription,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
        modifier = modifier,
    )
}
