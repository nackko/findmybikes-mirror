/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun ListRouletteRowHighlighter(modifier: Modifier = Modifier) {
    Icon(
        modifier =
            modifier
                .offset(x = -Padding.Small.L)
                .size(highlighterSize),
        painter = painterResource(resource = Icons.Roulette.startRowHighlighter),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseSurface,
    )
}
