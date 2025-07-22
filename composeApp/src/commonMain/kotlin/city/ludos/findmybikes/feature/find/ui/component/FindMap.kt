/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.ui.component

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import city.ludos.findmybikes.core.map.MapController
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.DARK
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl.LIGHT
import city.ludos.findmybikes.core.map.ui.MapView

@Composable
internal fun FindMap(modifier: Modifier = Modifier) {
    val isDarkMode = isSystemInDarkTheme()

    var mapController by remember { mutableStateOf<MapController?>(null) }

    LaunchedEffect(isDarkMode, mapController) {
        mapController?.setStyle(
            style = if (isDarkMode) DARK else LIGHT,
        )
    }

    MapView(
        modifier = modifier,
    ) { controller ->
        mapController = controller
    }
}
