/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.location.data.datasource.RemoteSearchLocationDataSource
import city.ludos.findmybikes.framework.network.di.HERE_HTTP_CLIENT_NAME
import city.ludos.findmybikes.framework.network.di.NOMINATIM_HTTP_CLIENT_NAME
import city.ludos.findmybikes.framework.network.location.api.HereApi
import city.ludos.findmybikes.framework.network.location.api.OsmNominatimApi
import city.ludos.findmybikes.framework.network.location.datasource.HereRemoteSearchLocationDataSource
import org.koin.core.qualifier.named
import org.koin.dsl.module

@KoverExclude
fun locationModule() =
    module {
        single<OsmNominatimApi> { OsmNominatimApi(httpClient = get(qualifier = named(NOMINATIM_HTTP_CLIENT_NAME))) }
        single<HereApi> { HereApi(httpClient = get(qualifier = named(HERE_HTTP_CLIENT_NAME))) }

        single<RemoteSearchLocationDataSource> {
            HereRemoteSearchLocationDataSource(
                api = get(),
            )
        }
    }
