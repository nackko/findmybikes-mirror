/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 07, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.aboutsheet.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.Alpha.SIXTY_PERCENT

@KoverExclude
@Composable
internal fun AboutDependencyLeafItemDescription(
    modifier: Modifier = Modifier,
    description: String,
) {
    Text(
        modifier =
            modifier
                .alpha(SIXTY_PERCENT),
        text = description,
        style = MaterialTheme.typography.bodyMedium,
    )
}
