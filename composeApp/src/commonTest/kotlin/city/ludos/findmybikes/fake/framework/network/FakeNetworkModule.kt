/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 08, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.framework.network

import city.ludos.findmybikes.framework.network.configure
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import org.koin.dsl.module

fun fakeNetworkModule(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
    module {
        single<HttpClient> {
            HttpClient(engineFactory = MockEngine) {
                engine { addHandler(handler) }
                configure()
            }
        }
    }
