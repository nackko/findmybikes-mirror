/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by ChatGPT.
 */

package city.ludos.findmybikes.framework.database.mobility.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.data.local.database.newTestDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class SqlDelightMobilityDataSourceTest {
    private fun newDb() = newTestDatabase()

    // --- Mobility network tests ---

    @Test
    fun `upsertMobilityNetworkList then getMobilityNetworkList returns mapped items ordered by name`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val db = newDb()
                val ds =
                    SqlDelightMobilityDataSource(
                        database = db,
                        scope = this.backgroundScope,
                    )

                // Names intentionally out of order by id, but will be sorted by name in SELECT
                val networks =
                    listOf(
                        MobilityNetworkDetails(
                            id = "id-b",
                            name = "B Net",
                            location = Coordinates(2.0, 20.0),
                            city = "CityB",
                            country = "CountryB",
                        ),
                        MobilityNetworkDetails(
                            id = "id-a",
                            name = "A Net",
                            location = Coordinates(1.0, 10.0),
                            city = "CityA",
                            country = "CountryA",
                        ),
                    )

                ds.upsertMobilityNetworkList(networks)
                advanceUntilIdle()

                val got = ds.getMobilityNetworkList()
                assertEquals(listOf("A Net", "B Net"), got.map { it.name })
                assertEquals(listOf("id-a", "id-b"), got.map { it.id })
                assertEquals(Coordinates(1.0, 10.0), got[0].location)
                assertEquals(Coordinates(2.0, 20.0), got[1].location)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `markAllMobilityNetworkAsNotCurrent + upsert subset + deleteUntouchedMobilityNetworks keeps only touched rows`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val db = newDb()
                val ds =
                    SqlDelightMobilityDataSource(
                        database = db,
                        scope = this.backgroundScope,
                    )

                val all =
                    listOf(
                        MobilityNetworkDetails("id-1", "One", Coordinates(0.0, 0.0), "C1", "X"),
                        MobilityNetworkDetails("id-2", "Two", Coordinates(1.0, 1.0), "C2", "X"),
                        MobilityNetworkDetails("id-3", "Three", Coordinates(2.0, 2.0), "C3", "X"),
                    )
                ds.upsertMobilityNetworkList(all)

                // mark all as not current
                ds.markAllMobilityNetworkAsNotCurrent()

                // touch only id-1 and id-3 (these become current again)
                ds.upsertMobilityNetworkList(listOf(all[0], all[2]))

                // now delete untouched (id-2 should be removed)
                ds.deleteUntouchedMobilityNetworks()
                advanceUntilIdle()

                val remaining = ds.getMobilityNetworkList().map { it.id }.sorted()
                assertEquals(listOf("id-1", "id-3"), remaining)
            } finally {
                Dispatchers.resetMain()
            }
        }

    // --- Station tests ---

    @OptIn(ExperimentalTime::class)
    @Test
    fun `upsertStationListForMobilityNetwork then getStationListByMobilityNetwork returns mapped stations ordered by name`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val db = newDb()
                val ds =
                    SqlDelightMobilityDataSource(
                        database = db,
                        scope = this.backgroundScope,
                    )

                // Need a network row to satisfy FK
                val network = MobilityNetworkDetails("net-1", "Net", Coordinates(0.0, 0.0), "City", "Country")
                ds.upsertMobilityNetworkList(listOf(network))

                val s1 =
                    Station(
                        id = "st-b",
                        name = "Bravo",
                        coordinates = Coordinates(2.0, 20.0),
                        availability =
                            StationAvailability(
                                freeBikeCount = 3,
                                emptySlotCount = 7,
                                totalSlotCount = 10,
                                availableEbikeCount = 1,
                            ),
                        lastUpdatedRemote = Instant.Companion.fromEpochMilliseconds(1_111),
                    )

                val s2 =
                    Station(
                        id = "st-a",
                        name = "Alpha",
                        coordinates = Coordinates(1.0, 10.0),
                        availability =
                            StationAvailability(
                                freeBikeCount = 5,
                                emptySlotCount = 5,
                                totalSlotCount = 10,
                                availableEbikeCount = 0,
                            ),
                        lastUpdatedRemote = Instant.Companion.fromEpochMilliseconds(2_222),
                    )

                ds.upsertStationListForMobilityNetwork("net-1", listOf(s1, s2))
                advanceUntilIdle()

                val got = ds.getStationListByMobilityNetwork("net-1").first()
                // ORDER BY name -> Alpha, Bravo
                assertEquals(listOf("Alpha", "Bravo"), got.map { it.name })
                // field mapping
                val alpha = got[0]
                assertEquals("st-a", alpha.id)
                assertEquals(Coordinates(1.0, 10.0), alpha.coordinates)
                assertEquals(5, alpha.availability.freeBikeCount)
                assertEquals(10, alpha.availability.totalSlotCount)
                assertEquals(0, alpha.availability.availableEbikeCount)
                assertEquals(Instant.Companion.fromEpochMilliseconds(2_222), alpha.lastUpdatedRemote)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `markAllStationsAsNotCurrentForNetwork + upsert subset + deleteUntouchedForNetwork deletes only for network`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val db = newDb()
                val ds =
                    SqlDelightMobilityDataSource(
                        database = db,
                        scope = this.backgroundScope,
                    )

                // Two networks
                val n1 =
                    MobilityNetworkDetails(
                        id = "net-1",
                        name = "N1",
                        location = Coordinates(0.0, 0.0),
                        city = "C",
                        country = "X",
                    )
                val n2 =
                    MobilityNetworkDetails(
                        id = "net-2",
                        name = "N2",
                        location = Coordinates(0.0, 0.0),
                        city = "C",
                        country = "X",
                    )
                ds.upsertMobilityNetworkList(listOf(n1, n2))

                fun st(
                    id: String,
                    name: String,
                    lat: Double,
                ) = Station(
                    id = id,
                    name = name,
                    coordinates = Coordinates(lat, 0.0),
                    availability = StationAvailability(1, 2, 3, 0),
                    lastUpdatedRemote = Instant.Companion.fromEpochMilliseconds(999),
                )

                // Seed stations for both networks
                ds.upsertStationListForMobilityNetwork("net-1", listOf(st("a", "A", 1.0), st("b", "B", 2.0)))
                ds.upsertStationListForMobilityNetwork("net-2", listOf(st("x", "X", 9.0)))

                // Mark all stations in net-1 as not current
                ds.markAllStationsAsNotCurrentForNetwork("net-1")

                // Touch only 'a' in net-1
                ds.upsertStationListForMobilityNetwork("net-1", listOf(st("a", "A", 1.0)))

                // Delete untouched for net-1 -> station 'b' is removed; net-2 unaffected
                ds.deleteUntouchedStationsForNetwork("net-1")
                advanceUntilIdle()

                val net1Ids = ds.getStationListByMobilityNetwork("net-1").first().map { it.id }
                val net2Ids = ds.getStationListByMobilityNetwork("net-2").first().map { it.id }

                assertEquals(listOf("a"), net1Ids)
                assertEquals(listOf("x"), net2Ids)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @OptIn(ExperimentalTime::class)
    @Test
    fun `upsertStationListForMobilityNetwork updates existing row and resets is_current`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val db = newDb()
                val ds =
                    SqlDelightMobilityDataSource(
                        database = db,
                        scope = this.backgroundScope,
                    )

                val network = MobilityNetworkDetails("net-3", "N3", Coordinates(0.0, 0.0), "C", "X")
                ds.upsertMobilityNetworkList(listOf(network))

                val original =
                    Station(
                        id = "same",
                        name = "Original",
                        coordinates = Coordinates(1.0, 1.0),
                        availability = StationAvailability(1, 1, 2, 0),
                        lastUpdatedRemote = Instant.Companion.fromEpochMilliseconds(100),
                    )
                ds.upsertStationListForMobilityNetwork("net-3", listOf(original))

                // Flip all to not current
                ds.markAllStationsAsNotCurrentForNetwork("net-3")

                // Update same PK with new values; upsert should set is_current back to 1
                val updated =
                    original.copy(
                        name = "Updated",
                        coordinates = Coordinates(2.0, 2.0),
                        availability = StationAvailability(9, 8, 7, 6),
                        lastUpdatedRemote = Instant.Companion.fromEpochMilliseconds(200),
                    )
                ds.upsertStationListForMobilityNetwork("net-3", listOf(updated))
                advanceUntilIdle()

                // Verify via read API
                val row = ds.getStationListByMobilityNetwork("net-3").first().single()
                assertEquals("Updated", row.name)
                assertEquals(Coordinates(2.0, 2.0), row.coordinates)
                assertEquals(9, row.availability.freeBikeCount)
                assertEquals(7, row.availability.totalSlotCount)
                assertEquals(6, row.availability.availableEbikeCount)
                assertEquals(Instant.Companion.fromEpochMilliseconds(200), row.lastUpdatedRemote)

                // Additionally, assert is_current == 1 using the raw query
                val raw = db.stationsQueries.selectStationById("net-3", "same").executeAsOne()
                assertTrue(raw.is_current == 1L, "Expected station row to be marked current after upsert")
            } finally {
                Dispatchers.resetMain()
            }
        }
}
