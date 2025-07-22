/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.di.KoinStarter

@KoverExclude
fun main() =
    application {
        KoinStarter.start()
        Window(
            onCloseRequest = ::exitApplication,
            title = "findmybikes",
        ) {
            App()
        }
    }
