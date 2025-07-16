/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.browser
import dev.jordond.compass.geolocation.browser.browser

class WasmPlatform : Platform {
    override val name: String = "Web with Kotlin/Wasm"
}

actual fun getPlatform(): Platform = WasmPlatform()

actual fun createCompassGeolocator() = Geolocator.browser()
