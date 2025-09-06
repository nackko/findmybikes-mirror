/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on Sept 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.datasource

import city.ludos.findmybikes.core.data.database.newTestDatabase
import city.ludos.findmybikes.framework.database.favorite.data.datasource.SqlDelightFavoriteDataSource
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SqlDelightFavoriteDataSourceTest {
    /** Builds a fresh in-memory DB for each test. */
    private fun newDs() = SqlDelightFavoriteDataSource(newTestDatabase())

    @Test
    fun `isFavoriteDestination returns false when id not present`() =
        runTest {
            val ds = newDs()

            assertFalse(ds.isFavoriteDestination("missing-id"))
        }

    @Test
    fun `insertStationFavoriteBase plus ref makes isFavoriteDestination true`() =
        runTest {
            val ds = newDs()

            val favId = "station-fav-1"
            ds.insertStationFavoriteBase(id = favId, mobilityNetworkId = "net-A")
            ds.insertStationFavoriteRef(baseId = favId, stationId = "st-001")

            assertTrue(ds.isFavoriteDestination(favId))
        }

    @Test
    fun `insertAddressFavoriteBase plus data makes isFavoriteDestination true`() =
        runTest {
            val ds = newDs()

            val favId = "address-fav-1"
            ds.insertAddressFavoriteBase(id = favId, mobilityNetworkId = "net-A")
            ds.insertAddressFavoriteData(
                baseId = favId,
                name = "123 Main St",
                latitude = 45.0,
                longitude = -73.0,
            )

            assertTrue(ds.isFavoriteDestination(favId))
        }

    @Test
    fun `insertPlaceFavoriteBase plus data makes isFavoriteDestination true`() =
        runTest {
            val ds = newDs()

            val favId = "place-fav-1"
            ds.insertPlaceFavoriteBase(id = favId, mobilityNetworkId = "net-A")
            ds.insertPlaceFavoriteData(
                baseId = favId,
                name = "Library",
                latitude = 46.1,
                longitude = -72.2,
                attributions = "None",
            )

            assertTrue(ds.isFavoriteDestination(favId))
        }

    @Test
    fun `getFavoriteListByMobilityNetwork returns empty for unknown network`() =
        runTest {
            val ds = newDs()

            // Nothing inserted for net-Z
            val list = ds.getFavoriteListByMobilityNetwork("net-Z")
            assertEquals(0, list.size)
        }

    @Test
    fun `getFavoriteListByMobilityNetwork filters by network id (mixed inserts)`() =
        runTest {
            val ds = newDs()

            // net-A: insert 3 favorites (station, place, address)
            val a1 = "A-station-1"
            ds.insertStationFavoriteBase(id = a1, mobilityNetworkId = "net-A")
            ds.insertStationFavoriteRef(baseId = a1, stationId = "st-1")

            val a2 = "A-place-1"
            ds.insertPlaceFavoriteBase(id = a2, mobilityNetworkId = "net-A")
            ds.insertPlaceFavoriteData(
                baseId = a2,
                name = "Coffee",
                latitude = 1.0,
                longitude = 2.0,
                attributions = "None",
            )

            val a3 = "A-address-1"
            ds.insertAddressFavoriteBase(id = a3, mobilityNetworkId = "net-A")
            ds.insertAddressFavoriteData(
                baseId = a3,
                name = "200 King",
                latitude = 3.0,
                longitude = 4.0,
            )

            // net-B: insert 1 favorite (station)
            val b1 = "B-station-1"
            ds.insertStationFavoriteBase(id = b1, mobilityNetworkId = "net-B")
            ds.insertStationFavoriteRef(baseId = b1, stationId = "st-9")

            val listA = ds.getFavoriteListByMobilityNetwork("net-A")
            val listB = ds.getFavoriteListByMobilityNetwork("net-B")

            // We only assert counts; mapping to domain is covered elsewhere.
            assertEquals(3, listA.size, "Expected 3 favorites for net-A")
            assertEquals(1, listB.size, "Expected 1 favorite for net-B")
        }

    @Test
    fun `inTransaction runs block and returns its value, committing inserts`() =
        runTest {
            val ds = newDs()

            val ret: String =
                ds.inTransaction {
                    val favId = "tx-address-1"
                    ds.insertAddressFavoriteBase(id = favId, mobilityNetworkId = "net-TX")
                    ds.insertAddressFavoriteData(
                        baseId = favId,
                        name = "10 Downing",
                        latitude = 51.5,
                        longitude = -0.1,
                    )
                    "ok"
                }

            assertEquals("ok", ret, "inTransaction should return block's value")

            // Insert should be committed
            assertTrue(ds.isFavoriteDestination("tx-address-1"))
            val list = ds.getFavoriteListByMobilityNetwork("net-TX")
            assertEquals(1, list.size)
        }
}
