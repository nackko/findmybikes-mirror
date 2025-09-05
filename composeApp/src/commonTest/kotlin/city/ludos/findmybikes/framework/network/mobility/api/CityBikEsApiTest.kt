/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.mobility.api

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CityBikEsApiTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `getNetworkStatus returns success when client yields valid JSON`() =
        runTest {
            // Given: client that returns 200 + our dummy DTO
            val dto = dummyMobilityNetworkStatusResponseDto()
            val payload = json.encodeToString(MobilityNetworkStatusResponseDto.serializer(), dto)

            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json() }
                    engine {
                        addHandler {
                            respond(
                                content = payload,
                                status = HttpStatusCode.Companion.OK,
                                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                            )
                        }
                    }
                }
            val api = CityBikEsApi(client)

            // When
            val result = api.getNetworkStatus("bixi-montreal")

            // Then
            assertTrue(result.isSuccess)
            assertEquals(dto, result.getOrNull())
        }

    @Test
    fun `getNetworkStatus returns failure on HTTP error status`() =
        runTest {
            // Given: client that returns a 500
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json() }
                    engine {
                        addHandler { respondError(HttpStatusCode.Companion.InternalServerError) }
                    }
                }
            val api = CityBikEsApi(client)

            // When
            val result = api.getNetworkStatus("bixi-montreal")

            // Then
            assertTrue(result.isFailure)
        }
}
