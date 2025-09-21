/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource.dto

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultLocationDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.toDomain
import city.ludos.findmybikes.fake.data.remote.nominatim.dto.dummySearchResultAddressDto
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SearchResultLocationDtoTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `empty name maps to SearchResult_Address with parsed coords and mapped address`() {
        val dto =
            SearchResultLocationDto(
                id = "osm-1",
                lat = "45.0001",
                lon = "-73.0002",
                name = "",
                address =
                    dummySearchResultAddressDto(
                        houseNumber = "123",
                        road = "Main St",
                        city = "Ville",
                        country = "Pays",
                    ),
            )

        val result = dto.toDomain()
        val addr = assertIs<SearchResult.Address>(result)

        assertEquals("osm-1", addr.id)
        assertEquals(Coordinates(45.0001, -73.0002), addr.coordinates)
        // spot-check a couple of fields came through the address mapper
        assertEquals("123", addr.address?.houseNumber)
        assertEquals("Main St", addr.address?.road)
    }

    @Test
    fun `non-empty name maps to SearchResult_Place with parsed coords and mapped address`() {
        val dto =
            SearchResultLocationDto(
                id = "osm-2",
                lat = "45.1",
                lon = "-73.2",
                name = "Test Place",
                address =
                    dummySearchResultAddressDto(
                        houseNumber = "9",
                        road = "Broadway",
                        city = "NYC",
                        country = "USA",
                    ),
            )

        val result = dto.toDomain()
        val place = assertIs<SearchResult.Place>(result)

        assertEquals("osm-2", place.id)
        assertEquals(Coordinates(45.1, -73.2), place.coordinates)
        assertEquals("Test Place", place.name)
        assertEquals("9", place.address?.houseNumber)
        assertEquals("Broadway", place.address?.road)
    }

    @Test
    fun `whitespace name is NOT empty - maps to Place as per implementation`() {
        val dto =
            SearchResultLocationDto(
                id = "osm-3",
                lat = "45",
                lon = "-73",
                name = "   ", // not empty, only blanks
                address = null,
            )

        val result = dto.toDomain()
        val place = assertIs<SearchResult.Place>(result)
        assertEquals("   ", place.name)
        assertNull(place.address) // address passed through
    }

    @Test
    fun `invalid lat lon fallback to 0_0`() {
        val dto =
            SearchResultLocationDto(
                id = "osm-4",
                lat = "N/A",
                lon = "oops",
                name = "Bad Coords",
                address = null,
            )

        val result = dto.toDomain()
        val place = assertIs<SearchResult.Place>(result)
        assertEquals(Coordinates(0.0, 0.0), place.coordinates)
    }

    @Test
    fun `null address is preserved as null for both Address and Place variants`() {
        // Address variant (empty name)
        val addressVariant =
            SearchResultLocationDto(
                id = "osm-5",
                lat = "1.0",
                lon = "2.0",
                name = "",
                address = null,
            ).toDomain()
        val srAddress = assertIs<SearchResult.Address>(addressVariant)
        assertNull(srAddress.address)

        // Place variant (non-empty name)
        val placeVariant =
            SearchResultLocationDto(
                id = "osm-6",
                lat = "3.0",
                lon = "4.0",
                name = "Has Name",
                address = null,
            ).toDomain()
        val srPlace = assertIs<SearchResult.Place>(placeVariant)
        assertNull(srPlace.address)
    }

    @Test
    fun `json deserializes osm_id and nested address, maps to Place`() {
        // language=json
        val payload =
            """
            {
              "osm_id": "osm-42",
              "lat": "48.8566",
              "lon": "2.3522",
              "name": "Paris 🗼",
              "address": {
                "house_number": "10",
                "road": "Rue de Rivoli",
                "city": "Paris",
                "state": "Île-de-France",
                "country": "FR"
              },
              "extra_key_ignored": true
            }
            """.trimIndent()

        val dto: SearchResultLocationDto = json.decodeFromString(payload)
        val domain = dto.toDomain()
        val place = assertIs<SearchResult.Place>(domain)

        assertEquals("osm-42", place.id)
        assertEquals(Coordinates(48.8566, 2.3522), place.coordinates)
        assertEquals("Paris 🗼", place.name)
        // spot-check nested address came through mapper
        assertEquals("10", place.address?.houseNumber)
        assertEquals("Rue de Rivoli", place.address?.road)
        assertEquals("Paris", place.address?.city)
        assertEquals("Île-de-France", place.address?.state)
        assertEquals("FR", place.address?.country)
    }

    @Test
    fun `json with empty name maps to Address and empty lat lon fallback to 0_0`() {
        // language=json
        val payload =
            """
            {
              "osm_id": "osm-empty",
              "lat": "",
              "lon": "",
              "name": "",
              "address": null
            }
            """.trimIndent()

        val dto: SearchResultLocationDto = json.decodeFromString(payload)
        val domain = dto.toDomain()
        val addr = assertIs<SearchResult.Address>(domain)

        // id mapped from osm_id; coordinates fall back via toDoubleOrNull ?: 0.0
        assertEquals("osm-empty", addr.id)
        assertEquals(Coordinates(0.0, 0.0), addr.coordinates)
        assertNull(addr.address)
    }

    @Test
    fun `json unknown keys are ignored and minimal fields still map`() {
        // language=json
        val payload =
            """
            {
              "osm_id": "osm-min",
              "lat": "45",
              "lon": "-73",
              "name": "Minimal",
              "ignored_1": 123,
              "ignored_2": { "nested": "obj" }
            }
            """.trimIndent()

        val dto: SearchResultLocationDto = json.decodeFromString(payload)
        val domain = dto.toDomain()
        val place = assertIs<SearchResult.Place>(domain)

        assertEquals("osm-min", place.id)
        assertEquals(Coordinates(45.0, -73.0), place.coordinates)
        assertEquals("Minimal", place.name)
        assertNull(place.address) // not present in JSON → null in domain
    }
}
