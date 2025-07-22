/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import city.ludos.findmybikes.di.KoinStarter
import kotlinx.browser.document

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    KoinStarter.start()
    ComposeViewport(document.body!!) {
        App()
    }
}
