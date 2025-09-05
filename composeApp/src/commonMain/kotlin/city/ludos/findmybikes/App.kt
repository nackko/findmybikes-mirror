/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.design.theme.FindMyBikesTheme
import city.ludos.findmybikes.framework.device.navigation.SetupNavHost
import org.jetbrains.compose.ui.tooling.preview.Preview

@KoverExclude
@Composable
@Preview
fun App() {
    FindMyBikesTheme {
        val navController = rememberNavController()
        SetupNavHost(navController = navController)
    }
}
