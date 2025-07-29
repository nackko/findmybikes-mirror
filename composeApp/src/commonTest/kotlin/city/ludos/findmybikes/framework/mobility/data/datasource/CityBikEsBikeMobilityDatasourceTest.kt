/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkListResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusResponseDto
import city.ludos.findmybikes.framework.mobility.data.api.CityBikEsApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CityBikEsBikeMobilityDatasourceTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `getStatus delegates to API and returns its result`() =
        runTest {
            // Given: a dummy DTO and an HttpClient whose MockEngine returns it as JSON
            val expectedDto = dummyMobilityNetworkStatusResponseDto()
            val payload = json.encodeToString(MobilityNetworkStatusResponseDto.serializer(), expectedDto)

            val client =
                HttpClient(MockEngine) {
                    install(Resources) // so executeToResult can resolve the resource
                    install(ContentNegotiation) {
                        // so executeToResult can deserialize JSON
                        json()
                    }
                    engine {
                        addHandler { _ ->
                            respond(
                                content = payload,
                                status = HttpStatusCode.OK,
                                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                            )
                        }
                    }
                }

            val api = CityBikEsApi(client)
            val datasource = CityBikEsBikeMobilityDatasource(api)

            // When
            val result = datasource.getStatus("id")

            // Then
            assertTrue(result.isSuccess, "Expected a successful Result")
            assertEquals(expectedDto, result.getOrNull(), "Datasource should return exactly what API returned")
        }

    @Test
    fun `getList delegates to API and returns its result`() =
        runTest {
            // Given: a dummy DTO and an HttpClient whose MockEngine returns it as JSON
            val expectedDto = dummyMobilityNetworkListResponseDto()
            val payload = json.encodeToString(MobilityNetworkListResponseDto.serializer(), expectedDto)

            val client =
                HttpClient(MockEngine) {
                    install(Resources) // so executeToResult can resolve the resource
                    install(ContentNegotiation) {
                        // so executeToResult can deserialize JSON
                        json()
                    }
                    engine {
                        addHandler { _ ->
                            respond(
                                content = payload,
                                status = HttpStatusCode.OK,
                                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                            )
                        }
                    }
                }

            val api = CityBikEsApi(client)
            val datasource = CityBikEsBikeMobilityDatasource(api)

            // When
            val result = datasource.getList()

            // Then
            assertTrue(result.isSuccess, "Expected a successful Result")
            assertEquals(expectedDto, result.getOrNull(), "Datasource should return exactly what API returned")
        }
}
