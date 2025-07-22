/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import MapLibre.MLNMapView
import MapLibre.MLNUserTrackingModeFollow
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL

@KoverExclude
@OptIn(ExperimentalForeignApi::class)
class IosMapLibreController(
    private val map: MLNMapView,
) : MapController {
    override fun setStyle(style: MapStyleUrl) {
        map.setStyleURL(
            styleURL = NSURL(string = style.url),
        )
    }

    internal fun startUserLocationTracking() {
        map.showsUserLocation = true
        map.userTrackingMode = MLNUserTrackingModeFollow
    }
}
