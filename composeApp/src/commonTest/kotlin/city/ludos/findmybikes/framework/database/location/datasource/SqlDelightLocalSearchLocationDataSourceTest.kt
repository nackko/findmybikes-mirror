/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025
 *
 * Created on September 03, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.location.datasource

import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.core.location.data.datasource.foldForSearch
import city.ludos.findmybikes.data.local.database.newTestDatabase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import city.ludos.findmybikes.core.mobility.domain.entity.Station as DomainStation

private const val NET_A = "netA"
private const val NET_B = "netB"

class SqlDelightLocalSearchLocationDataSourceTest {
    /** Fresh in-memory DB per test. */
    private fun newDb(): FindmybikesDatabase = newTestDatabase()

    /** Helper to upsert a station row with a correct folded name. */
    private fun upsert(
        db: FindmybikesDatabase,
        networkId: String,
        stationId: String,
        name: String,
        lat: Double = 0.0,
        lon: Double = 0.0,
        lastUpdatedRemote: Long = 0L,
    ) {
        db.stationsQueries.upsertStation(
            network_id = networkId,
            station_id = stationId,
            name = name,
            name_folded = foldForSearch(name),
            latitude = lat,
            longitude = lon,
            free_bike_count = 0,
            empty_slot_count = 0,
            total_slot_count = 0,
            available_ebike_count = 0,
            last_updated_remote = lastUpdatedRemote,
        )
    }

    @Test
    fun `returns empty list when no rows`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            val result: List<DomainStation> = ds.searchStationByNameContains(NET_A, "anything")
            assertTrue(result.isEmpty())
        }

    @Test
    fun `network filter - only rows from given network are returned`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            upsert(db, NET_A, "A1", "Alpha One")
            upsert(db, NET_B, "B1", "Alpha One") // same name, different network

            val result = ds.searchStationByNameContains(NET_A, "alpha")
            assertEquals(listOf("A1"), result.map { it.id })
        }

    @Test
    fun `is_current filter - ignores rows marked not current`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            // Seed two stations then mark all as not current
            upsert(db, NET_A, "A1", "Foo")
            upsert(db, NET_A, "A2", "Bar")
            db.stationsQueries.markAllAsNotCurrentForNetwork(NET_A)

            // Upsert one again -> is_current = 1 only for A2
            upsert(db, NET_A, "A2", "Bar")

            val result = ds.searchStationByNameContains(NET_A, "")
            assertEquals(listOf("A2"), result.map { it.id })
        }

    @Test
    fun `diacritics and case-insensitive contains match`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            upsert(db, NET_A, "S1", "École du Parc")
            upsert(db, NET_A, "S2", "Depot Central")

            // different casings & diacritics in the query must match "École du Parc"
            assertEquals(listOf("S1"), ds.searchStationByNameContains(NET_A, "ecole").map { it.id })
            assertEquals(listOf("S1"), ds.searchStationByNameContains(NET_A, "ÉCOLE").map { it.id })
            assertEquals(listOf("S1"), ds.searchStationByNameContains(NET_A, "Parc").map { it.id })
        }

    @Test
    fun `LIKE escaping - underscore percent and backslash are treated literally`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            upsert(db, NET_A, "U1", "A_B")
            upsert(db, NET_A, "P1", "A%Z")
            upsert(db, NET_A, "BS1", "A\\Z")

            // Query "_" should match only the underscore-named station (literal underscore)
            assertEquals(listOf("U1"), ds.searchStationByNameContains(NET_A, "_").map { it.id })

            // Query "%" should match only the percent-named station (literal percent)
            assertEquals(listOf("P1"), ds.searchStationByNameContains(NET_A, "%").map { it.id })

            // Query "\" should match only the backslash-named station (literal backslash)
            assertEquals(listOf("BS1"), ds.searchStationByNameContains(NET_A, "\\").map { it.id })
        }

    @Test
    fun `empty query does not crash and returns all current rows for the network`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            upsert(db, NET_A, "A1", "First")
            upsert(db, NET_A, "A2", "Second")
            upsert(db, NET_B, "B1", "OtherNet") // different network

            val result = ds.searchStationByNameContains(NET_A, "")
            // Should safely return all current rows in NET_A
            assertEquals(setOf("A1", "A2"), result.map { it.id }.toSet())
        }

    @Test
    fun `ordering is by name_folded then name`() =
        runTest {
            val db = newDb()
            val ds = SqlDelightLocalSearchLocationDataSource(db)

            // Intentionally shuffled casing/diacritics to test fold ordering
            upsert(db, NET_A, "S_b", "bêtA") // folded -> "beta"
            upsert(db, NET_A, "S_a", "Álpha") // folded -> "alpha"
            upsert(db, NET_A, "S_c", "alpha") // same folded as Álpha, name tie-breaker

            val result = ds.searchStationByNameContains(NET_A, "")
            // Expected order by name_folded ("alpha", "alpha", "beta"), then by name
            assertEquals(listOf("S_c", "S_a", "S_b"), result.map { it.id })
        }
}
