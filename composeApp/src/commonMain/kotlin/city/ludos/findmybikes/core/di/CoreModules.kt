/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.appstate.di.appStateModule
import city.ludos.findmybikes.core.data.database.di.databaseModule
import city.ludos.findmybikes.core.list.di.listModule
import city.ludos.findmybikes.core.location.di.locationModule
import city.ludos.findmybikes.core.map.di.mapModule
import city.ludos.findmybikes.core.mobility.di.mobilityModule

@KoverExclude
fun coreModules(platformContext: Any? = null) =
    listOf(
        mobilityModule(),
        locationModule(),
        appStateModule(),
        mapModule(platformContext = platformContext),
        listModule(),
        databaseModule(platformContext = platformContext),
    )
