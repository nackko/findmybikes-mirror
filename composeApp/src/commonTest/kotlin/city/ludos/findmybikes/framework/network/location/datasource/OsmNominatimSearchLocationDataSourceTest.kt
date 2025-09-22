/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResponseDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultAddressDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultLocationDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.toDomain
import city.ludos.findmybikes.framework.network.location.api.OsmNominatimApi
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
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OsmNominatimSearchLocationDataSourceTest {
    private val json =
        Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

    @Test
    fun `submitSearchQuery delegates to API and returns result`() =
        runTest {
            // Given: a dummy SearchResponseDto
            val dto: SearchResponseDto =
                listOf(
                    SearchResultLocationDto(
                        id = "id",
                        lat = "45.0",
                        lon = "-73.0",
                        name = "Test Place",
                        address =
                            SearchResultAddressDto(
                                houseNumber = "1",
                                road = "Road",
                                city = "City",
                                state = "ST",
                                country = "Country",
                            ),
                    ),
                )
            // Serialize List<SearchResultLocationDto>
            val payload =
                json.encodeToString(
                    ListSerializer(SearchResultLocationDto.serializer()),
                    dto,
                )

            // HttpClient returns 200 + JSON when q matches
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler { request ->
                            require(request.url.parameters["q"] == "query1")
                            respond(
                                content = payload,
                                status = HttpStatusCode.Companion.OK,
                                headers =
                                    headersOf(
                                        HttpHeaders.ContentType,
                                        ContentType.Application.Json.toString(),
                                    ),
                            )
                        }
                    }
                }
            val api = OsmNominatimApi(client)
            val dataSource = OsmNominatimRemoteSearchLocationDataSource(api)

            // When
            val result =
                dataSource.submitSearchQuery(
                    query = "query1",
                    narrowingCircleCenter = Coordinates(0.0, 0.0),
                )

            // Then
            assertEquals(dto.map { it -> it.toDomain() }, result)
        }

    @Test
    fun `submitSearchQuery throws on HTTP error`() =
        runTest {
            // Given: client always returns 500
            val client =
                HttpClient(MockEngine) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler { respondError(HttpStatusCode.InternalServerError) }
                    }
                }
            val api = OsmNominatimApi(client)
            val dataSource = OsmNominatimRemoteSearchLocationDataSource(api)

            // When/Then
            assertFailsWith<Throwable> {
                dataSource.submitSearchQuery(
                    query = "any",
                    narrowingCircleCenter =
                        Coordinates(
                            latitude = 0.0,
                            longitude = 0.0,
                        ),
                )
            }
        }

    @Test
    fun `submitSearchQuery throws on malformed JSON`() =
        runTest {
            // Given: client returns invalid JSON
            val client =
                HttpClient(MockEngine) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler {
                            respond(
                                content = "not json",
                                status = HttpStatusCode.OK,
                                headers =
                                    headersOf(
                                        HttpHeaders.ContentType,
                                        ContentType.Application.Json.toString(),
                                    ),
                            )
                        }
                    }
                }
            val api = OsmNominatimApi(client)
            val dataSource = OsmNominatimRemoteSearchLocationDataSource(api)

            // When/Then
            assertFailsWith<Throwable> {
                dataSource.submitSearchQuery(
                    query = "q",
                    narrowingCircleCenter =
                        Coordinates(
                            latitude = 0.0,
                            longitude = 0.0,
                        ),
                )
            }
        }
}
