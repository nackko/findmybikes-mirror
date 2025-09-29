/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import city.ludos.findmybikes.core.design.layout.Size

@Composable
internal fun ListRouletteMapControlHintIcon(
    modifier: Modifier = Modifier,
    painter: Painter,
) {
    Icon(
        modifier =
            modifier
                .size(Size.Medium.L),
        painter = painter,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface,
    )
}
