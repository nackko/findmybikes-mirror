/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import city.ludos.findmybikes.core.design.graphic.Icons
import city.ludos.findmybikes.core.design.layout.Padding
import city.ludos.findmybikes.core.design.layout.Size
import org.jetbrains.compose.resources.painterResource

@Composable
fun TripOriginRecapAvailability(
    vehicleCount: Int,
    vehicleCountColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "$vehicleCount",
            color = vehicleCountColor,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = Bold,
        )
        Spacer(
            modifier =
                Modifier
                    .width(Padding.Small.S),
        )
        Icon(
            painter = painterResource(resource = Icons.Bike.Plain.inverse),
            modifier =
                Modifier
                    .size(Size.Medium.M),
            contentDescription = null,
            tint = vehicleCountColor,
        )
    }
}
