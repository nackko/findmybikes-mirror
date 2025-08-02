/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold

@Composable
internal fun OriginListContentItemAvailability(
    text: String,
    textColor: Color,
    textAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        fontWeight = Bold,
        color = textColor,
        modifier =
            modifier
                .alpha(textAlpha),
    )
}
