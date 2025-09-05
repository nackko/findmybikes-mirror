/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.mobility.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.data.datasource.RemoteMobilityDataSource
import city.ludos.findmybikes.framework.network.di.CITYBIKES_HTTP_CLIENT_NAME
import city.ludos.findmybikes.framework.network.mobility.api.CityBikEsApi
import city.ludos.findmybikes.framework.network.mobility.datasource.CityBikEsBikeMobilityDatasource
import org.koin.core.qualifier.named
import org.koin.dsl.module

@KoverExclude
fun mobilityModule() =
    module {
        single<CityBikEsApi> { CityBikEsApi(httpClient = get(qualifier = named(CITYBIKES_HTTP_CLIENT_NAME))) }
        single<RemoteMobilityDataSource> { CityBikEsBikeMobilityDatasource(api = get()) }
    }
