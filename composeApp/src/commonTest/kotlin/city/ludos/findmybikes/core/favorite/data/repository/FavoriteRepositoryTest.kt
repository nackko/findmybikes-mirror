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
    // -------------------- addFavorite + isFavoriteDestination (Flow<Boolean>) --------------------

    @Test
    fun `addFavorite Address stores base and data and isFavoriteDestination emits true`() =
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

            // Base written once
            assertEquals(1, ds.addressBases.size)
            assertEquals(expectedId, ds.addressBases.single().id)
            assertEquals(NET_ID, ds.addressBases.single().networkId)

            // Data written once
            assertEquals(1, ds.addressDatas.size)
            val data = ds.addressDatas.single()
            assertEquals(expectedId, data.baseId)
            assertEquals(dest.coordinates.latitude, data.latitude)
            assertEquals(dest.coordinates.longitude, data.longitude)
            assertEquals(dest.address, data.address)

            // Presence check (Flow<Boolean>)
            assertTrue(repo.isFavoriteDestination(NET_ID, dest).first())
        }

    @Test
    fun `addFavorite Place stores base and data with name+coords and preserves nullable address`() =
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

            assertTrue(repo.isFavoriteDestination(NET_ID, placeWithAddress).first())

            // Now add a place with null address and ensure it’s recorded as null
            val placeNoAddress =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(10.0, 11.0),
                    name = "Cafe",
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

            assertTrue(repo.isFavoriteDestination(NET_ID, placeNoAddress).first())
        }

    @Test
    fun `addFavorite Station stores base and ref and isFavoriteDestination emits true`() =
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

            assertTrue(repo.isFavoriteDestination(NET_ID, dest).first())
        }

    @Test
    fun `isFavoriteDestination emits false when nothing stored`() =
        runTest {
            val repo = FavoriteRepository(FakeFavoriteDataSource())

            val nowhere =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Nowhere",
                    address = null,
                )

            assertFalse(repo.isFavoriteDestination(NET_ID, nowhere).first())
        }

    // -------------------- generateFavoriteId (new rules) --------------------

    @Test
    fun `generateFavoriteId Station has exact prefix and embeds network and station id`() {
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
    fun `generateFavoriteId Address is prefixed and uses 16-char hex digest of normalized address`() {
        val addr1 = Address(houseNumber = "123", road = "Main St", city = "Ville", country = "Pays")
        val addr2 = Address(houseNumber = "123", road = "MAIN ST", city = "VILLE", country = "PAYS") // case only

        val d1 =
            TripStep.Destination.DestinationAddress(
                coordinates = Coordinates(3.3, 4.4),
                name = "Home",
                address = addr1,
            )
        val d2 =
            TripStep.Destination.DestinationAddress(
                coordinates = Coordinates(9.9, 8.8),
                name = "Home Again",
                address = addr2,
            )

        val id1 = d1.generateFavoriteId("net-42")
        val id2 = d2.generateFavoriteId("net-42")

        // Prefix + network
        assertTrue(id1.startsWith("ADDRESS_net-42_"), "Expected ADDRESS_ prefix with network in id: $id1")

        // Suffix must be exactly 16 hex chars (we truncated the hex string)
        val suffix = id1.removePrefix("ADDRESS_net-42_")
        assertEquals(16, suffix.length, "Expected 16-char hex digest for address id suffix")

        // Case-insensitive & independent of coordinates/name
        assertEquals(id1, id2, "Expected same id for addresses differing only by case")
    }

    @Test
    fun `generateFavoriteId Place has prefix and three-part suffix (nameSanitized_latDigits_lonDigits)`() {
        val place =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(12.345678, -98.7654321),
                name = "The Big Office!!  ",
                address = Address(road = "Market", city = "Ville", country = "Pays"),
            )

        val id = place.generateFavoriteId("mn-1")
        assertTrue(id.startsWith("PLACE_mn-1_"))

        val suffix = id.removePrefix("PLACE_mn-1_")
        val parts = suffix.split("_")
        // nameSanitized, latDigits(<=8), lonDigits(<=8)
        assertEquals(3, parts.size, "Expected three suffix parts for place id")

        val namePart = parts[0]
        // lowercased, non [a-z0-9] removed, trimmed, and limited to 20 chars
        // "The Big Office!!" -> "thebigoffice"
        assertEquals("thebigoffice", namePart)

        val latPart = parts[1]
        val lonPart = parts[2]

        // Only digits, max length 8 (we strip '.' and '-')
        assertTrue(latPart.all { it.isDigit() } && latPart.length <= 8, "latPart should be digits, <= 8")
        assertTrue(lonPart.all { it.isDigit() } && lonPart.length <= 8, "lonPart should be digits, <= 8")

        // Changing coordinates should change the numeric parts
        val place2 =
            TripStep.Destination.DestinationPlace(
                coordinates = Coordinates(1.0, 2.0),
                name = "The Big Office!!  ",
                address = place.address,
            )
        val id2 = place2.generateFavoriteId("mn-1")
        val parts2 = id2.removePrefix("PLACE_mn-1_").split("_")
        assertEquals(namePart, parts2[0])
        assertNotEquals(latPart, parts2[1])
        assertNotEquals(lonPart, parts2[2])

        // Name case-insensitivity test
        val place3 = place.copy(name = "the big office!!")
        val id3 = place3.generateFavoriteId("mn-1")
        assertEquals(id, id3, "Name case changes should not change the id")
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
