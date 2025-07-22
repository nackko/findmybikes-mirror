/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 12, 2025 by nackko.
 */

package city.ludos.findmybikes

import android.app.Application
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.di.KoinStarter

@KoverExclude
class FindMyBikesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KoinStarter.start(platformContext = this@FindMyBikesApp)
    }
}
