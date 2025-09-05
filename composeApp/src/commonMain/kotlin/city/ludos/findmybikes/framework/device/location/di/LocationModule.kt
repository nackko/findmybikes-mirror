/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.device.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.framework.device.location.createCompassGeolocator
import city.ludos.findmybikes.framework.device.location.datasource.CompassUserLocationDataSource
import dev.jordond.compass.geolocation.Geolocator
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<Geolocator> { createCompassGeolocator() }

        single<UserLocationDataSource> { CompassUserLocationDataSource(compassClient = get()) }
    }
