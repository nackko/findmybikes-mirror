/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 07, 2025 by nackko. (tests updated)
 */

package city.ludos.findmybikes.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.favorite.data.datasource.FakeFavoriteDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class FavoriteRepositoryTest {
    // -------------------- addFavorite + isFavoriteDestination --------------------

    @Test
    fun `addFavorite Address stores base and data with coordinates+address and isFavoriteDestination returns true`() =
        runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val dest =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(45.0001, -73.0002),
                    name = "Home (ignored)",
                    address = Address(houseNumber = "123", road = "Main St", city = "Ville", country = "Pays"),
                )

            val expectedId = dest.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, dest)

            // Base written once with expected id/network
            assertEquals(1, ds.addressBases.size)
            assertEquals(expectedId, ds.addressBases.single().id)
            assertEquals(NET_ID, ds.addressBases.single().networkId)

            // Data written once with expected baseId + geo + full address
            assertEquals(1, ds.addressDatas.size)
            val data = ds.addressDatas.single()
            assertEquals(expectedId, data.baseId)
            assertEquals(dest.coordinates.latitude, data.latitude)
            assertEquals(dest.coordinates.longitude, data.longitude)
            assertEquals(dest.address, data.address)

            // Presence check
            assertTrue(repo.isFavoriteDestination(NET_ID, dest))
        }

    @Test
    fun `addFavorite Place stores base and data with name+coords+None attributions and preserves nullable address`() =
        runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val placeWithAddress =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(46.1, -72.2),
                    name = "Library",
                    address = Address(road = "Elm", city = "Ville", country = "Pays"),
                )
            val expectedId1 = placeWithAddress.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, placeWithAddress)

            assertEquals(1, ds.placeBases.size)
            assertEquals(expectedId1, ds.placeBases.single().id)
            assertEquals(NET_ID, ds.placeBases.single().networkId)

            assertEquals(1, ds.placeDatas.size)
            val d1 = ds.placeDatas.single()
            assertEquals(expectedId1, d1.baseId)
            assertEquals(placeWithAddress.name, d1.name)
            assertEquals(placeWithAddress.coordinates.latitude, d1.latitude)
            assertEquals(placeWithAddress.coordinates.longitude, d1.longitude)
            assertEquals("None", d1.attributions)
            assertEquals(placeWithAddress.address, d1.address)

            assertTrue(repo.isFavoriteDestination(NET_ID, placeWithAddress))

            // Now add a place with null address and ensure it’s recorded as null
            val placeNoAddress =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(10.0, 11.0),
                    name = "Café",
                    address = null,
                )
            val expectedId2 = placeNoAddress.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, placeNoAddress)

            assertEquals(2, ds.placeBases.size)
            assertTrue(ds.placeBases.any { it.id == expectedId2 && it.networkId == NET_ID })

            assertEquals(2, ds.placeDatas.size)
            val d2 = ds.placeDatas.last()
            assertEquals(expectedId2, d2.baseId)
            assertEquals(placeNoAddress.name, d2.name)
            assertEquals(placeNoAddress.coordinates.latitude, d2.latitude)
            assertEquals(placeNoAddress.coordinates.longitude, d2.longitude)
            assertEquals("None", d2.attributions)
            assertEquals(null, d2.address)

            assertTrue(repo.isFavoriteDestination(NET_ID, placeNoAddress))
        }

    @Test
    fun `addFavorite Station stores base and ref and isFavoriteDestination returns true`() =
        runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val dest =
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(47.2, -71.3),
                    name = "Dock 7",
                    stationId = "st-7",
                )

            val expectedId = dest.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, dest)

            // Base recorded
            assertEquals(1, ds.stationBases.size)
            assertEquals(expectedId, ds.stationBases.single().id)
            assertEquals(NET_ID, ds.stationBases.single().networkId)

            // Ref recorded
            assertEquals(1, ds.stationRefs.size)
            val ref = ds.stationRefs.single()
            assertEquals(expectedId, ref.baseId)
            assertEquals(dest.stationId, ref.stationId)

            assertTrue(repo.isFavoriteDestination(NET_ID, dest))
        }

    @Test
    fun `isFavoriteDestination returns false when nothing stored`() =
        runTest {
            val repo = FavoriteRepository(FakeFavoriteDataSource())

            val nowhere =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Nowhere",
                    address = null,
                )

            assertFalse(repo.isFavoriteDestination(NET_ID, nowhere))
        }

    // -------------------- generateFavoriteId behavior --------------------

    @Test
    fun `generateFavoriteId for Station has exact prefix and embeds network and station id`() {
        val dest =
            TripStep.Destination.DestinationStation(
                coordinates = Coordinates(1.0, 2.0),
                name = "Any",
                stationId = "S123",
            )
        val id = dest.generateFavoriteId("mn-9")
        assertEquals("STATION_mn-9_S123", id)
    }

    @Test
    fun `generateFavoriteId for Address is stable and prefixed, case-insensitive on address fields`() {
        val addr1 = Address(houseNumber = "123", road = "Main St", city = "Ville", country = "Pays")
        val addr2 = Address(houseNumber = "123", road = "MAIN ST", city = "VILLE", country = "PAYS") // different case

        val d1 =
            TripStep.Destination.DestinationAddress(
                coordinates = Coordinates(3.3, 4.4),
                name = "Home",
                address = addr1,
            )
        val d2 =
            TripStep.Destination.DestinationAddress(
                coordinates = Coordinates(9.9, 8.8), // coords do not affect ID
                name = "Home Again",
                address = addr2,
            )

        val id1 = d1.generateFavoriteId("net-42")
        val id2 = d2.generateFavoriteId("net-42")

        // Prefix + network included
        assertTrue(id1.startsWith("ADDRESS_net-42_"), "Expected ADDRESS_ prefix with network in id: $id1")

        // Case-insensitivity via lowercase() in generator
        assertEquals(id1, id2, "Expected same favorite id for addresses differing only by case")
    }

    @Test
    fun `generateFavoriteId for Place includes name-hash and address-hash parts and is case-insensitive on name`() {
        val addr = Address(houseNumber = "10", road = "Oak Ave", city = "Ville", country = "Pays")

        val p1 =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(0.0, 0.0),
                name = "Library",
                address = addr,
            )
        val p2 =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(1.0, 1.0),
                name = "library", // case change only
                address = addr,
            )

        val id1 = p1.generateFavoriteId("mn-1")
        val id2 = p2.generateFavoriteId("mn-1")

        assertTrue(id1.startsWith("PLACE_mn-1_"), "Expected PLACE_ prefix with network in id: $id1")
        // There should be two hashed segments separated by '_' after the prefix
        val suffixParts = id1.removePrefix("PLACE_mn-1_").split("_")
        assertEquals(2, suffixParts.size, "Expected two hash parts for place id: nameHash_addressHash")

        // Name hashing is case-insensitive due to lowercase().trim()
        assertEquals(id1, id2, "Expected same id for name case difference with same address")

        // Changing address should change the second hash
        val p3 =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(1.0, 1.0),
                name = "Library",
                address = Address(houseNumber = "11", road = "Oak Ave", city = "Ville", country = "Pays"),
            )
        val id3 = p3.generateFavoriteId("mn-1")
        assertNotEquals(id1, id3, "Expected id to change when the address changes")

        // When address is null, we still get a two-part suffix; second part derived from empty string hash
        val p4 =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(2.0, 2.0),
                name = "Library",
                address = null,
            )
        val id4 = p4.generateFavoriteId("mn-1")
        val parts4 = id4.removePrefix("PLACE_mn-1_").split("_")
        assertEquals(2, parts4.size)
    }

    // -------------------- getFavoriteList passthrough & per-network isolation --------------------

    @Test
    fun `getFavoriteList emits values provided by data source and updates on change`() =
        runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val f0 = emptyList<Favorite>()
            ds.setFavoritesForNetwork("mn-A", f0)

            // First snapshot
            val first = repo.getFavoriteList("mn-A").first()
            assertEquals(f0, first)

            // Update inside the data source should be observed by the same flow
            val fav1 =
                Favorite(
                    id = "fav-1",
                    displayName = "Home",
                    uiIndex = 0,
                    destination =
                        TripStep.Destination.DestinationAddress(
                            coordinates = Coordinates(1.0, 2.0),
                            name = "Home",
                            address = Address(houseNumber = "1", road = "Main", city = "Ville", country = "Pays"),
                        ),
                )
            ds.setFavoritesForNetwork("mn-A", listOf(fav1))

            val second = repo.getFavoriteList("mn-A").first()
            assertEquals(listOf(fav1), second)
        }

    @Test
    fun `getFavoriteList flows are independent per mobility network`() =
        runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val favA =
                Favorite(
                    id = "A1",
                    displayName = "Work",
                    uiIndex = 0,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(3.0, 4.0),
                            name = "Office",
                            address = Address(road = "Market", city = "Ville", country = "Pays"),
                        ),
                )
            val favB =
                Favorite(
                    id = "B1",
                    displayName = "Gym",
                    uiIndex = 0,
                    destination =
                        TripStep.Destination.DestinationPlace(
                            coordinates = Coordinates(5.0, 6.0),
                            name = "Gym",
                            address = null,
                        ),
                )

            ds.setFavoritesForNetwork("mn-A", listOf(favA))
            ds.setFavoritesForNetwork("mn-B", listOf(favB))

            val listA = repo.getFavoriteList("mn-A").first()
            val listB = repo.getFavoriteList("mn-B").first()

            assertEquals(listOf(favA), listA)
            assertEquals(listOf(favB), listB)
        }

    companion object {
        private const val NET_ID = "net-42"
    }
}
