/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounter
import city.ludos.findmybikes.framework.network.configureCitybikEs
import city.ludos.findmybikes.framework.network.configureNominatim
import io.ktor.client.HttpClient
import org.koin.core.qualifier.named
import org.koin.dsl.module

@KoverExclude
fun networkModule() =
    module {
        single { ActiveNetworkRequestCounter() }
        single<HttpClient>(qualifier = named(CITYBIKES_HTTP_CLIENT_NAME)) {
            HttpClient {
                configureCitybikEs(activeNetworkRequestCounter = get())
            }
        }
        single<HttpClient>(qualifier = named(NOMINATIM_HTTP_CLIENT_NAME)) {
            HttpClient {
                configureNominatim()
            }
        }
    }

const val CITYBIKES_HTTP_CLIENT_NAME = "citybikes"
const val NOMINATIM_HTTP_CLIENT_NAME = "nominatim"
