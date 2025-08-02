/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign.Companion.Center

@Composable
internal fun OriginListContentItemName(
    text: String,
    textColor: Color,
    textAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        textAlign = Center,
        color = textColor,
        style = MaterialTheme.typography.bodyLarge,
        modifier =
            modifier
                .alpha(textAlpha),
    )
}
