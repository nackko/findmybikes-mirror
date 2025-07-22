/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.initializeMapSdk
import org.koin.core.module.Module
import org.koin.dsl.module

@KoverExclude
fun mapModule(platformContext: Any?): Module =
    module {
        single(createdAtStart = true) {
            initializeMapSdk(platformContext)
        }
    }
