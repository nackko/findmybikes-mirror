/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TripOriginRecapName(
    tripOriginName: String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = tripOriginName,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.inverseOnSurface,
    )
}
