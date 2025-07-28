/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 20, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.data.datasource.SearchLocationDataSource
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.createCompassGeolocator
import city.ludos.findmybikes.framework.location.data.api.OsmNominatimApi
import city.ludos.findmybikes.framework.location.data.datasource.CompassUserLocationDataSource
import city.ludos.findmybikes.framework.location.data.datasource.OsmNominatimSearchLocationDataSource
import city.ludos.findmybikes.framework.network.di.NOMINATIM_HTTP_CLIENT_NAME
import dev.jordond.compass.geolocation.Geolocator
import org.koin.core.qualifier.named
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<Geolocator> { createCompassGeolocator() }

        single<UserLocationDataSource> { CompassUserLocationDataSource(compassClient = get()) }

        single<OsmNominatimApi> { OsmNominatimApi(httpClient = get(qualifier = named(NOMINATIM_HTTP_CLIENT_NAME))) }

        single<SearchLocationDataSource> {
            OsmNominatimSearchLocationDataSource(
                api = get(),
            )
        }
    }
