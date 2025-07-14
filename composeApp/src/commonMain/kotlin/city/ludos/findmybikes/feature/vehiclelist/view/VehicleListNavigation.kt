/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.view

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.vehiclelist.ui.VehicleListView
import city.ludos.findmybikes.navigation.Destination.VehicleList

@KoverExclude
fun NavGraphBuilder.vehicleListNavigation() {
    composable(route = VehicleList.route) {
        VehicleListView()
    }
}
