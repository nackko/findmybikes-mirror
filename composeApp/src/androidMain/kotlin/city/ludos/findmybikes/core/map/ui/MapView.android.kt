/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.AndroidMapLibreController
import city.ludos.findmybikes.core.map.MapController
import org.maplibre.android.maps.MapView

@KoverExclude
@Composable
actual fun MapView(
    modifier: Modifier,
    onMapReady: (MapController) -> Unit,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapView(context).apply {
                getMapAsync { map ->
                    val mapController = AndroidMapLibreController(mapView = this, map = map)
                    mapController.startUserLocationTracking(context = context)
                    onMapReady(mapController)
                }
            }
        },
        update = { /* no-op */ },
    )
}
