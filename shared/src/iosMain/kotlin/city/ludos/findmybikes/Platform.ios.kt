/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.mobile
import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun createCompassGeolocator() = Geolocator.mobile()

actual fun initializeMapSdk(platformContext: Any?) { /*no op*/ }
