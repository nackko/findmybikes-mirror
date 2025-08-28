/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import city.ludos.findmybikes.core.annotation.KoverExclude
import io.ktor.client.call.HttpClientCall
import io.ktor.client.plugins.api.ClientPlugin
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.createClientPlugin
import kotlinx.coroutines.Job

@KoverExclude
class ActiveNetworkRequestCounterPluginConfig {
    lateinit var counter: ActiveNetworkRequestCounter
}

val ActiveNetworkRequestCounterPlugin: ClientPlugin<ActiveNetworkRequestCounterPluginConfig> =
    createClientPlugin(
        name = ACTIVE_NETWORK_REQUEST_COUNTER,
        createConfiguration = ::ActiveNetworkRequestCounterPluginConfig,
    ) {
        val counter = pluginConfig.counter

        on(Send) { request ->
            counter.increase()
            try {
                val call: HttpClientCall = proceed(request)
                val job = call.coroutineContext[Job]
                if (job != null) {
                    job.invokeOnCompletion { counter.decrease() }
                } else {
                    // extremely rare: no Job in context; fail-safe
                    counter.decrease()
                }
                call
            } catch (t: Throwable) {
                counter.decrease()
                throw t
            }
        }
    }

internal const val ACTIVE_NETWORK_REQUEST_COUNTER = "ActiveNetworkRequestCounter"
