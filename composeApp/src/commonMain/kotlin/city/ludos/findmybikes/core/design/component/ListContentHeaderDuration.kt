/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.core.design.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

@Composable
fun ListContentHeaderDuration(
    iconPainter: Painter,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = iconPainter,
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
