/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.config.di

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.framework.network.ActiveNetworkRequestCounter
import city.ludos.findmybikes.framework.network.config.configureCitybikEs
import city.ludos.findmybikes.framework.network.config.configureHere
import city.ludos.findmybikes.framework.network.config.configureNominatim
import city.ludos.findmybikes.framework.network.di.CITYBIKES_HTTP_CLIENT_NAME
import city.ludos.findmybikes.framework.network.di.HERE_HTTP_CLIENT_NAME
import city.ludos.findmybikes.framework.network.di.NOMINATIM_HTTP_CLIENT_NAME
import io.ktor.client.HttpClient
import org.koin.core.qualifier.named
import org.koin.dsl.module

@KoverExclude
fun configModule() =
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
        single<HttpClient>(qualifier = named(HERE_HTTP_CLIENT_NAME)) {
            HttpClient {
                configureHere()
            }
        }
    }
