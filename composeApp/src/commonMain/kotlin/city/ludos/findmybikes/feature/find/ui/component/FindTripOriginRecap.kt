/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import city.ludos.findmybikes.feature.originrecap.ui.TripOriginRecapView

@Composable
internal fun FindTripOriginRecap(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxSize(),
        contentAlignment = TopCenter,
    ) {
        TripOriginRecapView(
            modifier =
                Modifier
                    .testTag(tag = TRIP_ORIGIN_RECAP_TAG),
        )
    }
}

internal const val TRIP_ORIGIN_RECAP_TAG = "FindTripOriginRecap:TripOriginRecapView"
