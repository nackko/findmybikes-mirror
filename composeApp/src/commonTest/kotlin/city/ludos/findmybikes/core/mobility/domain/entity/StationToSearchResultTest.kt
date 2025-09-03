/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import city.ludos.findmybikes.core.domain.location.entity.SearchResult as DomainSearchResult

@OptIn(ExperimentalTime::class)
class StationToSearchResultTest {
    @Test
    fun `maps id and coordinates to SearchResult_Station`() {
        val station =
            Station(
                id = "st-1",
                name = "My Station",
                coordinates = Coordinates(45.0, -73.0),
                availability =
                    StationAvailability(
                        freeBikeCount = 5,
                        emptySlotCount = 10,
                        totalSlotCount = 15,
                        availableEbikeCount = 2,
                    ),
                lastUpdatedRemote = Instant.fromEpochMilliseconds(123_456L),
            )

        val mapped = station.toSearchResult()
        val sr = assertIs<DomainSearchResult.Station>(mapped)

        assertEquals("st-1", sr.id)
        assertEquals(Coordinates(45.0, -73.0), sr.coordinates)
        assertEquals("My Station", sr.name)
    }

    @Test
    fun `availability and lastUpdatedRemote do not affect mapping`() {
        val baseCoords = Coordinates(1.23, 4.56)

        val a =
            Station(
                id = "same",
                name = "SameName",
                coordinates = baseCoords,
                availability = StationAvailability(1, 2, 3, 4),
                lastUpdatedRemote = Instant.fromEpochMilliseconds(111L),
            )
        val b =
            Station(
                id = "same",
                name = "SameName",
                coordinates = baseCoords,
                availability = StationAvailability(9, 9, 9, 9),
                lastUpdatedRemote = Instant.fromEpochMilliseconds(999_999L),
            )

        val srA = assertIs<DomainSearchResult.Station>(a.toSearchResult())
        val srB = assertIs<DomainSearchResult.Station>(b.toSearchResult())

        // Both map to identical SearchResult.Station, since availability/lastUpdatedRemote are ignored
        assertEquals(srA.id, srB.id)
        assertEquals(srA.name, srB.name)
        assertEquals(srA.coordinates, srB.coordinates)
    }
}
