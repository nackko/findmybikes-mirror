/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.common.navigation

import city.ludos.findmybikes.core.common.entity.Coordinates
import city.ludos.findmybikes.core.common.geomath.distanceTo
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun Coordinates.estimateTravelDuration(
    to: Coordinates,
    by: VehicleType,
): Duration = (distanceTo(destination = to).meters / by.averageUrbanSpeed.metersPerSecond).seconds
