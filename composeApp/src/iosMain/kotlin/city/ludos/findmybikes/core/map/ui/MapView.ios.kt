/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map.ui

import MapLibre.MLNMapView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.IosMapLibreController
import city.ludos.findmybikes.core.map.MapController
import kotlinx.cinterop.ExperimentalForeignApi

@KoverExclude
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun MapView(
    modifier: Modifier,
    onMapReady: (MapController) -> Unit,
) {
    UIKitView(
        modifier = modifier,
        factory = {
            MLNMapView().apply {
                val mapController = IosMapLibreController(map = this)
                mapController.startUserLocationTracking()
                onMapReady(mapController)
            }
        },
    )
}
