/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import android.annotation.SuppressLint
import android.content.Context
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import org.maplibre.android.location.LocationComponent
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style

@KoverExclude
class AndroidMapLibreController(
    private val map: MapLibreMap,
) : MapController {
    private var locationComponent: LocationComponent? = null

    override fun setStyle(style: MapStyleUrl) {
        map.setStyle(
            Style.Builder().fromUri(style.url),
        )
    }

    @SuppressLint("MissingPermission")
    internal fun startUserLocationTracking(context: Context) {
        map.getStyle { style ->
            locationComponent =
                map.locationComponent.apply {
                    val locationComponentOptions =
                        LocationComponentOptions
                            .builder(context)
                            .build()

                    activateLocationComponent(
                        LocationComponentActivationOptions
                            .builder(context, style)
                            .locationComponentOptions(locationComponentOptions)
                            .build(),
                    )

                    cameraMode = CameraMode.TRACKING

                    isLocationComponentEnabled = true
                }
            locationComponent?.zoomWhileTracking(15.0, 1000L, null)
        }
    }
}
