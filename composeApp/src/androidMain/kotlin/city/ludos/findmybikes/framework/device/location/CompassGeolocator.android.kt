/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.device.location

import city.ludos.findmybikes.core.annotation.KoverExclude
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.mobile

@KoverExclude
actual fun createCompassGeolocator() = Geolocator.mobile()
