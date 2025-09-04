/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class Coordinates(
    val latitude: Double,
    val longitude: Double,
)

@KoverExclude
fun Coordinates.asLatLon(): String = this.latitude.toString() + "," + this.longitude.toString()
