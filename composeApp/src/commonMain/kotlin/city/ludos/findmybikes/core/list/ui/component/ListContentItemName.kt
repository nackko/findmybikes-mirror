/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color

@Composable
fun ListContentItemName(
    text: String,
    textColor: Color,
    textAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.bodyLarge,
        modifier =
            modifier
                .alpha(textAlpha),
    )
}
