/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.appstate.di.appStateModule
import city.ludos.findmybikes.framework.location.di.locationModule
import city.ludos.findmybikes.framework.mobility.di.mobilityModule
import city.ludos.findmybikes.framework.network.di.networkModule

@KoverExclude
fun frameworkModules() =
    listOf(
        networkModule(),
        mobilityModule(),
        locationModule(),
        appStateModule(),
    )
