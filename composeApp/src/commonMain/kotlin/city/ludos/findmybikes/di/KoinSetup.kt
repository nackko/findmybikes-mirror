/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.di.coreModules
import city.ludos.findmybikes.core.mobility.domain.usecase.initializeNavigationAppContext
import city.ludos.findmybikes.data.di.dataModules
import city.ludos.findmybikes.feature.di.featureModules
import city.ludos.findmybikes.framework.di.frameworkModules
import city.ludos.findmybikes.initializeCurrentLanguageBcp47
import city.ludos.findmybikes.initializeMapSdk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.context.startKoin
import org.koin.dsl.module

@KoverExclude
object KoinStarter {
    private val koinApp by lazy {
        startKoin {
            modules(
                modules =
                    module {
                        single(createdAtStart = true) {
                            initializeCurrentLanguageBcp47(platformContext = platformContext)
                            initializeMapSdk(platformContext = platformContext)
                            initializeNavigationAppContext(platformContext = platformContext)
                        }
                    } +
                        coreModules() +
                        dataModules(platformContext = platformContext) +
                        frameworkModules().flatten() +
                        featureModules() +
                        module {
                            single<CoroutineScope> {
                                CoroutineScope(context = SupervisorJob() + Dispatchers.Default)
                            }
                        },
            )
        }
    }

    private var platformContext: Any? = null

    fun start(platformContext: Any? = null) {
        KoinStarter.platformContext = platformContext
        koinApp
    }
}
