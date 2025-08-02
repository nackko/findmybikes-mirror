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

actual object CameraPaddingConstants {
    actual val TOP: Int
        get() = 70
    actual val MIN_START_PADDING: Int
        get() = 30
    actual val MIN_BOTTOM_PADDING: Int
        get() = 30
    actual val MIN_END_PADDING: Int
        get() = 30
    actual val TRIP_RECAP_PADDING: Int
        get() = 170
    actual val FAB_HORIZONTAL_PADDING: Int
        get() = 100
    actual val FAB_VERTICAL_PADDING: Int
        get() = 100
}
