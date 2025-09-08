/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 06, 2025 by nackko. (updated for FakeFavoriteRepository mapper)
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.favorite.data.repository.FakeFavoriteRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsFavoriteDestinationUseCaseTest {
    // Provide the required mapper for FakeFavoriteRepository
    private fun repo(): FakeFavoriteRepository =
        FakeFavoriteRepository(
            toFavorite = { dest ->
                Favorite(
                    id = "fav-${dest.hashCode().toString(16)}",
                    displayName = dest.name, // simple, deterministic label for tests
                    uiIndex = 0,
                    destination = dest,
                )
            },
        )

    @Test
    fun `returns false when destination not a favorite`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationUseCase(repo)

            val netId = "net-A"
            val dest =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Home",
                    address = Address(houseNumber = "10", road = "Main"),
                )

            val result = useCase(mobilityNetworkId = netId, destination = dest)
            assertFalse(result)
        }

    @Test
    fun `returns true after repository adds the destination`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationUseCase(repo)

            val netId = "net-A"
            val dest =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(3.0, 4.0),
                    name = "Library",
                    address = Address(road = "Elm"),
                )

            // Add it first
            repo.addFavorite(mobilityNetworkId = netId, favoriteDestination = dest)

            val result = useCase(mobilityNetworkId = netId, destination = dest)
            assertTrue(result)
        }

    @Test
    fun `network id is respected (favorite in A is not favorite in B)`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationUseCase(repo)

            val netA = "net-A"
            val netB = "net-B"
            val dest =
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(5.0, 6.0),
                    name = "Dock-9",
                    stationId = "st-9",
                )

            repo.addFavorite(mobilityNetworkId = netA, favoriteDestination = dest)

            val inA = useCase(mobilityNetworkId = netA, destination = dest)
            val inB = useCase(mobilityNetworkId = netB, destination = dest)

            assertTrue(inA)
            assertFalse(inB)
        }

    @Test
    fun `works for all destination kinds (Address, Place, Station)`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationUseCase(repo)
            val netId = "net-X"

            val address =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(10.0, 11.0),
                    name = "Home",
                    address = Address(houseNumber = "123", road = "King"),
                )
            val place =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(12.0, 13.0),
                    name = "Coffee",
                    address = null,
                )
            val station =
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(14.0, 15.0),
                    name = "Dock-1",
                    stationId = "st-1",
                )

            // Add each one then verify true
            repo.addFavorite(netId, address)
            repo.addFavorite(netId, place)
            repo.addFavorite(netId, station)

            assertTrue(useCase(netId, address))
            assertTrue(useCase(netId, place))
            assertTrue(useCase(netId, station))
        }
}
