/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 11, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.device.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.find.view.findNavigation
import city.ludos.findmybikes.framework.device.navigation.Destination.Find

@KoverExclude
@Composable
fun SetupNavHost(
    navController: NavHostController,
    startDestination: String = Find.route,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        findNavigation()
    }
}
