/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.extension

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.entity.Angle
import city.ludos.findmybikes.core.domain.navigation.entity.Distance
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// Great-circle distance (haversine formula)
internal fun Coordinates.distanceTo(destination: Coordinates): Distance {
    val earthRadiusM = 6_371_000.0
    val lat1 = Angle.fromDegrees(degrees = latitude).radians
    val lat2 = Angle.fromDegrees(degrees = destination.latitude).radians
    val dLat = Angle.fromDegrees(degrees = (destination.latitude - latitude)).radians
    val dLon = Angle.fromDegrees(degrees = (destination.longitude - longitude)).radians

    val a =
        sin(dLat / 2).pow(2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
    val c = 2 * asin(sqrt(a))

    return Distance.fromMeters(earthRadiusM * c)
}
