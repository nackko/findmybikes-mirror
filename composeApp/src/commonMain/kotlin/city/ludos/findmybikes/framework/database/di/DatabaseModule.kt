/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.database.adapter.di.adapterModule
import city.ludos.findmybikes.framework.database.appstate.di.appStateModule
import city.ludos.findmybikes.framework.database.favorite.di.favoriteModule
import city.ludos.findmybikes.framework.database.location.di.locationModule
import city.ludos.findmybikes.framework.database.mobility.di.mobilityModule

@KoverExclude
fun databaseModule() =
    listOf(
        appStateModule(),
        locationModule(),
        mobilityModule(),
        favoriteModule(),
        adapterModule(),
    )
