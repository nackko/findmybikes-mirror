/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.framework.network

import city.ludos.findmybikes.framework.network.config.configureBase
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import org.koin.dsl.module

/**
 * Provides a fake HttpClient backed by [MockEngine], configured with Ktor's core plugins.
 *
 * @param handler Responds to each request. Can throw to simulate network exceptions.
 * @param clientConfig Optional additional HttpClientConfig (e.g., configureCitybikEs or configureNominatim).
 *                     Defaults to core configuration [configureBase].
 */
fun fakeNetworkModule(
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    clientConfig: HttpClientConfig<*>.() -> Unit = { configureBase() },
) = module {
    single<HttpClient> {
        HttpClient(engineFactory = MockEngine) {
            engine { addHandler(handler) }
            // Install core plugins: Resources, ContentNegotiation, Timeout, Logging, Retry, & ResponseValidator
            clientConfig()
        }
    }
}
