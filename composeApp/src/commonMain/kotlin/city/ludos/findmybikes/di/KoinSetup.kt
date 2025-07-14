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
fun initializeKoin() =
    startKoin {
        modules(modules = coreModules() + frameworkModules() + featureModules())
    }
