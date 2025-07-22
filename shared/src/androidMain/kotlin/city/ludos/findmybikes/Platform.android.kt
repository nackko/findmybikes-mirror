/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import android.content.Context
import android.os.Build
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.mobile
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun createCompassGeolocator() = Geolocator.mobile()

actual fun initializeMapSdk(platformContext: Any?) {
    platformContext?.let {
        @Suppress("UNCHECKED_CAST")
        val ctx = platformContext as Context
        MapLibre.getInstance(
            ctx,
            null,
            WellKnownTileServer.MapLibre,
        )
    }
}
