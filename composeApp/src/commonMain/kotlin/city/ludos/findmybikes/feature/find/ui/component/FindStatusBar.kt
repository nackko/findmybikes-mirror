/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 24, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import city.ludos.findmybikes.core.design.theme.Colors

@Composable
internal fun FindStatusBar(modifier: Modifier = Modifier) {
    Text(
        text = "coming soon",
        textAlign = Center,
        color = Colors.onPrimaryDark,
        modifier =
            modifier
                .background(color = Colors.primaryDark),
    )
}
