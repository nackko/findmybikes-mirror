/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.extension

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun Coordinates.estimateTravelDuration(
    to: Coordinates,
    by: VehicleType,
): Duration = (distanceTo(destination = to).meters / by.averageUrbanSpeed.metersPerSecond).seconds
