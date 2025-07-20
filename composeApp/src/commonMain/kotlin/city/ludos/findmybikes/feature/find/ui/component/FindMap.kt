/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.find.ui.MAP_TAG

@Composable
internal fun FindMap(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .testTag(tag = MAP_TAG),
        contentAlignment = Center,
    ) {
        Text(
            text = "Coming soon",
            style = MaterialTheme.typography.titleLarge,
        )
    }
}
