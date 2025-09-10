/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import app.cash.turbine.test
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.favorite.data.repository.FavoriteRepository
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.fake.core.favorite.data.datasource.FakeFavoriteDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsFavoriteDestinationFlowUseCaseTest {
    private fun repo(): FavoriteRepository = FavoriteRepository(FakeFavoriteDataSource())

    @Test
    fun `returns false when destination not a favorite`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationFlowUseCase(repo)

            val netId = "net-A"
            val dest =
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(1.0, 2.0),
                    name = "Home",
                    address = Address(houseNumber = "10", road = "Main"),
                )

            val flow = useCase(netId, dest)
            assertFalse(flow.first())
        }

    @Test
    fun `returns true after repository adds the destination`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationFlowUseCase(repo)

            val netId = "net-A"
            val dest =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(3.0, 4.0),
                    name = "Library",
                    address = Address(road = "Elm"),
                )

            // Add it first
            repo.addFavorite(netId, dest)

            assertTrue(useCase(netId, dest).first())
        }

    @Test
    fun `network id is respected (favorite in A is not favorite in B)`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationFlowUseCase(repo)

            val netA = "net-A"
            val netB = "net-B"
            val dest =
                TripStep.Destination.DestinationStation(
                    coordinates = Coordinates(5.0, 6.0),
                    name = "Dock-9",
                    stationId = "st-9",
                )

            repo.addFavorite(netA, dest)

            assertTrue(useCase(netA, dest).first())
            assertFalse(useCase(netB, dest).first())
        }

    @Test
    fun `works for all destination kinds (Address, Place, Station)`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationFlowUseCase(repo)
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

            repo.addFavorite(netId, address)
            repo.addFavorite(netId, place)
            repo.addFavorite(netId, station)

            assertTrue(useCase(netId, address).first())
            assertTrue(useCase(netId, place).first())
            assertTrue(useCase(netId, station).first())
        }

    @Test
    fun `flow emits updates when destination becomes favorite`() =
        runTest {
            val repo = repo()
            val useCase = IsFavoriteDestinationFlowUseCase(repo)

            val netId = "net-live"
            val dest =
                TripStep.Destination.DestinationPlace(
                    coordinates = Coordinates(1.2, 3.4),
                    name = "Cafe",
                    address = null,
                )

            useCase(netId, dest).test {
                // Initial presence should be false
                assertFalse(awaitItem())

                // When we add it, presence flips to true
                repo.addFavorite(netId, dest)
                assertTrue(awaitItem())

                cancelAndIgnoreRemainingEvents()
            }
        }
}
