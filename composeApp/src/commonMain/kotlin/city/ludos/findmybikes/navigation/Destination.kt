/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.navigation

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
sealed class Destination(
    val route: String,
) {
    @KoverExclude
    data object VehicleList : Destination(route = VEHICLE_LIST_ROUTE)
}

private const val VEHICLE_LIST_ROUTE = "vehicleList"
