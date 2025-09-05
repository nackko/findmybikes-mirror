/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.location.api

import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResponseDto
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResultAddressDto
import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResultLocationDto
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

class OsmNominatimApiTest {
    private val json =
        Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

    @Test
    fun `getSearchResult returns success when client yields valid JSON`() =
        runTest {
            // Given: a dummy SearchResponseDto with one entry
            val dto: SearchResponseDto =
                listOf(
                    SearchResultLocationDto(
                        id = "id",
                        lat = "45.0",
                        lon = "-73.0",
                        name = "Montreal",
                        address =
                            SearchResultAddressDto(
                                houseNumber = "123",
                                road = "Rue",
                                city = "Montreal",
                                state = "QC",
                                country = "Canada",
                            ),
                    ),
                )
            // Correctly serialize a List<SearchResultLocationDto>
            val payload =
                json.encodeToString(
                    ListSerializer(SearchResultLocationDto.serializer()),
                    dto,
                )

            // And an HttpClient that returns 200 + our dummy payload
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler { request ->
                            // verify query parameter
                            if (request.url.parameters["q"] == "test-query") {
                                respond(
                                    content = payload,
                                    status = HttpStatusCode.Companion.OK,
                                    headers =
                                        headersOf(
                                            HttpHeaders.ContentType,
                                            ContentType.Application.Json.toString(),
                                        ),
                                )
                            } else {
                                respondError(HttpStatusCode.Companion.BadRequest)
                            }
                        }
                    }
                }
            val api = OsmNominatimApi(client)

            // When
            val result = api.getSearchResult("test-query")

            // Then
            assertTrue(result.isSuccess)
            assertEquals(dto, result.getOrNull())
        }

    @Test
    fun `getSearchResult returns failure on HTTP error status`() =
        runTest {
            // Given: client that always 500s
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler { respondError(HttpStatusCode.Companion.InternalServerError) }
                    }
                }
            val api = OsmNominatimApi(client)

            // When
            val result = api.getSearchResult("anything")

            // Then
            assertTrue(result.isFailure)
        }

    @Test
    fun `getSearchResult returns failure on malformed JSON`() =
        runTest {
            // Given: client that returns invalid JSON
            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json(json) }
                    engine {
                        addHandler {
                            respond(
                                content = "not a json",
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

            // When
            val result = api.getSearchResult("query")

            // Then
            assertTrue(result.isFailure)
        }
}
