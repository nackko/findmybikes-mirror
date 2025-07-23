/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.feature.map.view.ui.FindMapView

@Composable
internal fun FindContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
    ) {
        FindHorizontalPager(
            modifier =
                Modifier
                    .weight(1f),
        )

        FindMapView(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
        )
    }
}
