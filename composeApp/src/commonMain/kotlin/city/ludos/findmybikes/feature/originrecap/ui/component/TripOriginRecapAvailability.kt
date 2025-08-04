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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import findmybikes.composeapp.generated.resources.Res
import findmybikes.composeapp.generated.resources.vehicle_availability_count
import org.jetbrains.compose.resources.stringResource

@Composable
fun TripOriginRecapAvailability(
    vehicleCount: Int,
    vehicleCountColor: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "${stringResource(Res.string.vehicle_availability_count)}: $vehicleCount",
        color = vehicleCountColor,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = Bold,
        modifier = modifier,
    )
}
