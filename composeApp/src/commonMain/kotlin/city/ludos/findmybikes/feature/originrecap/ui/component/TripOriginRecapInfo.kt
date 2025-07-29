/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.core.design.layout.Padding.Medium

@Composable
fun TripOriginRecapInfo(
    isProgressIndicatorVisible: Boolean,
    tripOriginName: String,
    vehicleCount: Int,
    vehicleCountColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = CenterHorizontally,
        modifier = modifier,
    ) {
        if (isProgressIndicatorVisible) {
            CircularProgressIndicator(
                modifier =
                    Modifier
                        .padding(horizontal = Medium.M),
            )
        } else {
            TripOriginRecapName(
                tripOriginName = tripOriginName,
            )

            TripOriginRecapAvailability(
                vehicleCount = vehicleCount,
                vehicleCountColor = vehicleCountColor,
            )
        }
    }
}
