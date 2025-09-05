/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.network.mobility.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.toDomain
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkListResponseDto
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusResponseDto
import city.ludos.findmybikes.framework.network.mobility.api.CityBikEsApi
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
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CityBikEsBikeMobilityDatasourceTest {
    private val json = Json { encodeDefaults = true }

    @Test
    fun `getStationListByMobilityNetwork delegates to API and returns mapped station list`() =
        runTest {
            // Given: a dummy DTO and an HttpClient whose MockEngine returns it as JSON
            val expectedDto = dummyMobilityNetworkStatusResponseDto()
            val payload = json.encodeToString(MobilityNetworkStatusResponseDto.serializer(), expectedDto)

            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources) // so API can resolve its resources
                    install(ContentNegotiation) { json() } // JSON de/serialization
                    engine {
                        addHandler { _ ->
                            respond(
                                content = payload,
                                status = HttpStatusCode.Companion.OK,
                                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                            )
                        }
                    }
                }

            val api = CityBikEsApi(client)
            val datasource = CityBikEsBikeMobilityDatasource(api)

            // When
            val result = datasource.getStationListByMobilityNetwork("id")

            // Then
            val expectedStationList = expectedDto.toDomain().stationList
            assertTrue(result.isSuccess, "Expected a successful Result")
            assertEquals(expectedStationList, result.getOrNull(), "Datasource should return the mapped station list")
        }

    @Test
    fun `getMobilityNetworkList delegates to API and returns mapped list`() =
        runTest {
            // Given: a dummy DTO and an HttpClient whose MockEngine returns it as JSON
            val expectedDto = dummyMobilityNetworkListResponseDto()
            val payload = json.encodeToString(MobilityNetworkListResponseDto.serializer(), expectedDto)

            val client =
                HttpClient(MockEngine.Companion) {
                    install(Resources)
                    install(ContentNegotiation) { json() }
                    engine {
                        addHandler { _ ->
                            respond(
                                content = payload,
                                status = HttpStatusCode.Companion.OK,
                                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                            )
                        }
                    }
                }

            val api = CityBikEsApi(client)
            val datasource = CityBikEsBikeMobilityDatasource(api)

            // When
            val result = datasource.getMobilityNetworkList()

            // Then
            val expectedList = expectedDto.toDomain()
            assertTrue(result.isSuccess, "Expected a successful Result")
            assertEquals(expectedList, result.getOrNull(), "Datasource should return the mapped mobility network list")
        }
}
