/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 02, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.triprecap.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import city.ludos.findmybikes.core.design.layout.Padding

@Composable
fun TripRecapTotalDurationText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = Bold,
        modifier =
            modifier
                .padding(end = Padding.Small.S),
    )
}
