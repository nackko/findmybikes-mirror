/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.data.datasource.LocationDataSource
import city.ludos.findmybikes.core.mobility.data.datasource.MobilityDataSource
import city.ludos.findmybikes.createCompassGeolocator
import city.ludos.findmybikes.framework.mobility.data.api.CityBik_esApi
import city.ludos.findmybikes.framework.mobility.data.datasource.CityBik_esBikeMobilityDatasource
import city.ludos.findmybikes.framework.mobility.data.datasource.CompassLocationDataSource
import city.ludos.findmybikes.framework.network.configure
import dev.jordond.compass.geolocation.Geolocator
import io.ktor.client.HttpClient
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single<CityBik_esApi> { CityBik_esApi(httpClient = get()) }

        single<MobilityDataSource> { CityBik_esBikeMobilityDatasource(api = get()) }

        single<Geolocator> { createCompassGeolocator() }

        single<LocationDataSource> { CompassLocationDataSource(compassClient = get()) }

        single {
            HttpClient {
                configure()
            }
        }
    }
