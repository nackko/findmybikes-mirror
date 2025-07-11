/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.vehiclelist.view.vehicleListNavigation
import city.ludos.findmybikes.navigation.Destination.VehicleList

@KoverExclude
@Composable
fun SetupNavHost(
    navController: NavHostController,
    startDestination: String = VehicleList.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        vehicleListNavigation()
    }
}
