/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadString
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.favorite.data.datasource.FakeFavoriteDataSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FavoriteRepositoryTest {
    @Test
    fun `addFavorite Address stores base and data and isFavoriteDestination returns true`() =
        kotlinx.coroutines.test.runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val dest =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(45.0, -73.0),
                    name = "Home (ignored by repo for address)",
                    address = Address(houseNumber = "123", road = "Main St", city = "Ville", country = "Pays"),
                )

            val expectedId = dest.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, dest)

            // Base written once with expected id/network
            assertEquals(1, ds.addressBases.size)
            assertEquals(expectedId, ds.addressBases.single().id)
            assertEquals(NET_ID, ds.addressBases.single().networkId)

            // Data written once with expected baseId, derived name and coordinates
            assertEquals(1, ds.addressDatas.size)
            val data = ds.addressDatas.single()
            assertEquals(expectedId, data.baseId)
            assertEquals(dest.address.toHouseNumberAndRoadString(), data.name)
            assertEquals(dest.coordinates.latitude, data.lat)
            assertEquals(dest.coordinates.longitude, data.lon)

            // isFavoriteDestination must return true
            assertTrue(repo.isFavoriteDestination(NET_ID, dest))
        }

    @Test
    fun `addFavorite Place stores base and data with 'None' attributions and isFavoriteDestination returns true`() =
        kotlinx.coroutines.test.runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val dest =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(46.1, -72.2),
                    name = "Library",
                    address = Address(road = "Elm", city = "Ville", country = "Pays"),
                )

            val expectedId = dest.generateFavoriteId(NET_ID)

            repo.addFavorite(NET_ID, dest)

            // Base
            assertEquals(1, ds.placeBases.size)
            assertEquals(expectedId, ds.placeBases.single().id)
            assertEquals(NET_ID, ds.placeBases.single().networkId)

            // Data
            assertEquals(1, ds.placeDatas.size)
            val data = ds.placeDatas.single()
            assertEquals(expectedId, data.baseId)
            assertEquals(dest.name, data.name)
            assertEquals(dest.coordinates.latitude, data.lat)
            assertEquals(dest.coordinates.longitude, data.lon)
            assertEquals("None", data.attributions)

            assertTrue(repo.isFavoriteDestination(NET_ID, dest))
        }

    @Test
    fun `addFavorite Station stores base and ref and isFavoriteDestination returns true`() =
        kotlinx.coroutines.test.runTest {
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

            // Base
            assertEquals(1, ds.stationBases.size)
            assertEquals(expectedId, ds.stationBases.single().id)
            assertEquals(NET_ID, ds.stationBases.single().networkId)

            // Ref
            assertEquals(1, ds.stationRefs.size)
            val ref = ds.stationRefs.single()
            assertEquals(expectedId, ref.baseId)
            assertEquals(dest.stationId, ref.stationId)

            assertTrue(repo.isFavoriteDestination(NET_ID, dest))
        }

    @Test
    fun `isFavoriteDestination returns false when nothing stored`() =
        kotlinx.coroutines.test.runTest {
            val ds = FakeFavoriteDataSource()
            val repo = FavoriteRepository(ds)

            val dest =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Nowhere",
                    address = null,
                )

            assertFalse(repo.isFavoriteDestination(NET_ID, dest))
        }
}

private const val NET_ID = "net-42"
