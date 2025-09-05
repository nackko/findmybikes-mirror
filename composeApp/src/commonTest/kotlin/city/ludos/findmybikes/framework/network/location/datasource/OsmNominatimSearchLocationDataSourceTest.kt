/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.datasource

import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResultAddressDto
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResultLocationDto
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
import kotlin.test.assertTrue

class OsmNominatimSearchLocationDataSourceTest {
    private val json =
        Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

    @Test
    fun `submitSearchQuery delegates to API and returns success`() =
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
            val result = dataSource.submitSearchQuery("query1")

            // Then
            assertTrue(result.isSuccess)
            assertEquals(dto, result.getOrNull())
        }

    @Test
    fun `submitSearchQuery returns failure on HTTP error`() =
        runTest {
            // Given: client always returns 500
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler { respondError(HttpStatusCode.Companion.InternalServerError) }
                    }
                }
            val api = OsmNominatimApi(client)
            val dataSource = OsmNominatimRemoteSearchLocationDataSource(api)

            // When
            val result = dataSource.submitSearchQuery("any")

            // Then
            assertTrue(result.isFailure)
        }

    @Test
    fun `submitSearchQuery returns failure on malformed JSON`() =
        runTest {
            // Given: client returns invalid JSON
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler {
                            respond(
                                content = "not json",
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
            val result = dataSource.submitSearchQuery("q")

            // Then
            assertTrue(result.isFailure)
        }
}
