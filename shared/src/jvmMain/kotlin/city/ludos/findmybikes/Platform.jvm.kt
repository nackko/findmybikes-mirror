/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import dev.jordond.compass.geolocation.Geolocator

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun createCompassGeolocator(): Geolocator {
    TODO("Not yet implemented")
}

actual fun initializeMapSdk(platformContext: Any?) {
}
