/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.di.coreModules
import city.ludos.findmybikes.feature.di.featureModules
import city.ludos.findmybikes.framework.di.frameworkModules
import org.koin.core.context.startKoin

@KoverExclude
object KoinStarter {
    private val koinApp by lazy {
        startKoin {
            modules(modules = coreModules(platformContext = platformContext) + frameworkModules() + featureModules())
        }
    }

    private var platformContext: Any? = null

    fun start(platformContext: Any? = null) {
        KoinStarter.platformContext = platformContext
        koinApp
    }
}
