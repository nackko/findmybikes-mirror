/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveNetworkRequestCounterPluginTest {
    private fun clientWith(
        counter: ActiveNetworkRequestCounter,
        engine: MockEngine,
    ): HttpClient =
        HttpClient(engine) {
            install(ActiveNetworkRequestCounterPlugin) {
                this.counter = counter
            }
        }

    @Test
    fun `increments while in-flight and decrements on success`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val engine =
                MockEngine { _ ->
                    // Hold the response so we can assert "in-flight"
                    gate.await()
                    respond("OK", status = HttpStatusCode.OK)
                }

            val counter = ActiveNetworkRequestCounter()
            val client = clientWith(counter, engine)

            // Launch the request but don't let it complete yet
            val job = async { client.get("https://test/success").bodyAsText() }

            // Allow the pipeline to reach the engine; plugin should have incremented
            runCurrent()
            assertEquals(1, counter.inFlight.value, "Counter should be 1 while request is in-flight")

            // Release the response and finish
            gate.complete(Unit)
            runCurrent() // process response + body read
            assertEquals("OK", job.await())
            assertEquals(0, counter.inFlight.value, "Counter should return to 0 after completion")
        }

    @Test
    fun `decrements when an exception occurs before call is obtained`() =
        runTest {
            val engine =
                MockEngine { _ ->
                    // Simulate a failure thrown during sending (before HttpClientCall is returned)
                    error("boom")
                }

            val counter = ActiveNetworkRequestCounter()
            val client = clientWith(counter, engine)

            // The plugin should increase(), then catch, then decrease() again
            assertFails { client.get("https://test/fail") }
            // Drain coroutines
            runCurrent()

            assertEquals(0, counter.inFlight.value, "Counter must be 0 after a failed send")
        }

    @Test
    fun `handles multiple concurrent requests and returns to zero`() =
        runTest {
            val gate1 = CompletableDeferred<Unit>()
            val gate2 = CompletableDeferred<Unit>()

            val engine =
                MockEngine { req ->
                    when (req.url.encodedPath) {
                        "/one" -> {
                            gate1.await()
                            respond("ONE", status = HttpStatusCode.OK)
                        }
                        "/two" -> {
                            gate2.await()
                            respond("TWO", status = HttpStatusCode.OK)
                        }
                        else -> respond("?", status = HttpStatusCode.OK)
                    }
                }

            val counter = ActiveNetworkRequestCounter()
            val client = clientWith(counter, engine)

            val j1 = async { client.get("https://test/one").bodyAsText() }
            val j2 = async { client.get("https://test/two").bodyAsText() }

            // Both requests have entered the pipeline → counter should be 2
            runCurrent()
            assertEquals(2, counter.inFlight.value, "Two concurrent requests should push counter to 2")

            // Let the first request complete fully; its onCompletion() will decrement the counter.
            gate1.complete(Unit)
            assertEquals("ONE", j1.await())

            // Second request still blocked → counter should now be 1
            assertEquals(1, counter.inFlight.value, "After completing one request, counter should be 1")

            // Finish the second request
            gate2.complete(Unit)
            assertEquals("TWO", j2.await())

            // Back to zero
            assertEquals(0, counter.inFlight.value, "Counter should return to 0 after all complete")
        }
}
