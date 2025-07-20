/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.data.datasource.LocationDataSource
import city.ludos.findmybikes.createCompassGeolocator
import city.ludos.findmybikes.framework.location.data.datasource.CompassLocationDataSource
import dev.jordond.compass.geolocation.Geolocator
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<Geolocator> { createCompassGeolocator() }

        single<LocationDataSource> { CompassLocationDataSource(compassClient = get()) }
    }
