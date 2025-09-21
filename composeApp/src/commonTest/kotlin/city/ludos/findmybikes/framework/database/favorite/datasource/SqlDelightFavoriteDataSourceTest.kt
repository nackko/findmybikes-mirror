/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.datasource

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.data.local.database.newTestDatabase
import city.ludos.findmybikes.framework.database.favorite.data.datasource.SqlDelightFavoriteDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SqlDelightFavoriteDataSourceTest {
    @Test
    fun `isFavoriteId emits false when id not present`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            ds.isFavoriteId("missing-id").test {
                assertFalse(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `insertStationFavoriteBase plus ref flips isFavoriteId to true`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            val favId = "station-fav-1"
            ds.isFavoriteId(favId).test {
                // Initial value should be false
                assertFalse(awaitItem())

                // Do inserts
                ds.insertStationFavoriteBase(id = favId, mobilityNetworkId = "net-A")
                ds.insertStationFavoriteRef(baseId = favId, stationId = "st-001")

                // Next emission should be true
                assertTrue(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `insertAddressFavoriteBase plus data flips isFavoriteId to true`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            val favId = "address-fav-1"
            ds.isFavoriteId(favId).test {
                assertFalse(awaitItem())

                ds.insertAddressFavoriteBase(id = favId, mobilityNetworkId = "net-A")
                ds.insertAddressFavoriteData(
                    baseId = favId,
                    latitude = 45.0,
                    longitude = -73.0,
                    address = Address(houseNumber = "123 Main St"),
                )

                assertTrue(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `insertPlaceFavoriteBase plus data flips isFavoriteId to true`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            val favId = "place-fav-1"
            ds.isFavoriteId(favId).test {
                assertFalse(awaitItem())

                ds.insertPlaceFavoriteBase(id = favId, mobilityNetworkId = "net-A")
                ds.insertPlaceFavoriteData(
                    baseId = favId,
                    name = "Library",
                    latitude = 46.1,
                    longitude = -72.2,
                    attributions = "None",
                    address = null, // nullable supported
                )

                assertTrue(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `getFavoriteListByMobilityNetwork returns empty for unknown network`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            val list = ds.getFavoriteListByMobilityNetwork("net-Z").first()
            assertEquals(0, list.size)
        }

    @Test
    fun `getFavoriteListByMobilityNetwork filters by network id (mixed inserts)`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            // net-A: station, place, address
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
                address = null,
            )

            val a3 = "A-address-1"
            ds.insertAddressFavoriteBase(id = a3, mobilityNetworkId = "net-A")
            ds.insertAddressFavoriteData(
                baseId = a3,
                latitude = 3.0,
                longitude = 4.0,
                address = Address(houseNumber = "200 King"),
            )

            // net-B: station
            val b1 = "B-station-1"
            ds.insertStationFavoriteBase(id = b1, mobilityNetworkId = "net-B")
            ds.insertStationFavoriteRef(baseId = b1, stationId = "st-9")

            val listA = ds.getFavoriteListByMobilityNetwork("net-A").first()
            val listB = ds.getFavoriteListByMobilityNetwork("net-B").first()

            // We assert counts; the SelectAllFavorites -> Favorite mapping is validated elsewhere.
            assertEquals(3, listA.size, "Expected 3 favorites for net-A")
            assertEquals(1, listB.size, "Expected 1 favorite for net-B")
        }

    @Test
    fun `getFavoriteListByMobilityNetwork emits updates on new inserts`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)
            val networkId = "net-live"

            ds.getFavoriteListByMobilityNetwork(networkId).test {
                // Initial emission is empty
                assertEquals(0, awaitItem().size)

                // Insert one favorite (place) within a "transaction"
                ds.inTransaction {
                    val id = "live-place-1"
                    ds.insertPlaceFavoriteBase(id = id, mobilityNetworkId = networkId)
                    ds.insertPlaceFavoriteData(
                        baseId = id,
                        name = "Cafe",
                        latitude = 10.0,
                        longitude = 20.0,
                        attributions = "N/A",
                        address = null,
                    )
                }

                // Next emission should include the new item
                assertEquals(1, awaitItem().size)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `inTransaction returns block value and commits inserts`() =
        runTest {
            val ds = SqlDelightFavoriteDataSource(database = newTestDatabase(), scope = this)

            val ret: String =
                ds.inTransaction {
                    val favId = "tx-address-1"
                    ds.insertAddressFavoriteBase(id = favId, mobilityNetworkId = "net-TX")
                    ds.insertAddressFavoriteData(
                        baseId = favId,
                        latitude = 51.5,
                        longitude = -0.1,
                        address = Address(houseNumber = "10 Downing"),
                    )
                    "ok"
                }

            assertEquals("ok", ret, "inTransaction should return block's value")

            // Verify presence and list content via flows
            assertTrue(ds.isFavoriteId("tx-address-1").first())
            val list = ds.getFavoriteListByMobilityNetwork("net-TX").first()
            assertEquals(1, list.size)
        }
}
