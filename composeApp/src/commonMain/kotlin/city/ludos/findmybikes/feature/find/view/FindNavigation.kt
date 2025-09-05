/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.find.view

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.feature.find.ui.FindView
import city.ludos.findmybikes.framework.device.navigation.Destination.Find

@KoverExclude
fun NavGraphBuilder.findNavigation() {
    composable(route = Find.route) {
        FindView()
    }
}
