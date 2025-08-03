/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by ChatGPT.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class SetOptimalTripUseCaseTest {
    /**
     * Scenario: direct walk is faster (origin and destination are the same), so totalDuration >= directWalkDuration;
     * the use case should not set origin or destination stations.
     */
    @Test
    fun `direct walk faster sets no origin or destination stations`() =
        runTest {
            // user origin at (0,0)
            val userOriginRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            // destination is same as origin -> direct walk duration zero
            val tripDestinationRepo = FakeEmptyLocationRepository()
            SetTripDestinationUseCase(tripDestinationRepo)(
                TripStep.Destination(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Same",
                    address = Address(),
                ),
            )
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(tripDestinationRepo)

            // mobility network with the default multiple stations (so some trips exist)
            val mobilityRepo = FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo)

            // repository where the optimal trip will write origin/destination stations
            val tripRepo = FakeEmptyLocationRepository()
            val setOptimalTripUseCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(tripRepo),
                    get20BestTripListUseCaseFlow =
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                            getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                            getTripDestinationUseCase = getTripDestinationFlowUseCase,
                            scope = this.backgroundScope, // <- use backgroundScope to avoid hanging/leaked jobs
                        ),
                )

            // Invoke the use case
            setOptimalTripUseCase()

            // Since direct walk is zero and any trip will have totalDuration > 0, nothing should be set.
            assertNull(GetTripOriginStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationStationFlowUseCase(tripRepo)().value)
        }

    /**
     * Scenario: best trip (via bike) is faster than walking directly. We craft origin at (0,0),
     * destination at (1000,0), and stations exactly at those points so that
     * trip via stations is shorter (bike leg is faster than walking).
     * Expect both origin and destination stations to be set.
     */
    @Test
    fun `best trip better than direct walk sets origin and destination stations`() =
        runTest {
            // Arrange: user origin
            val userCoords = Coordinates(0.0, 0.0)
            val locationRepo = FakeSuccessLocationRepository(Result.success(userCoords))

            // Arrange: destination far away so direct walk is expensive
            val destinationCoords = Coordinates(100.0, 0.0)
            val tripDestination =
                TripStep.Destination(
                    coordinates = destinationCoords,
                    name = "FarDest",
                    address = Address("SomeAddress"),
                )
            // Pre-set destination so Get20BestTripListUseCaseFlow can emit non-empty list
            SetTripDestinationUseCase(locationRepo)(tripDestination)

            // Build a custom mobility network status where:
            // - origin station is at user location (0,0) so walk to it is zero
            // - destination station is at the final destination (100,0) so walk from it is zero
            // This makes the composed trip duration = bike time from 0 to 100, which should be less than walking 100.
            val baseStatus = dummyMobilityNetworkMultipleStations()
            val originStation =
                baseStatus.stationList.first().copy(
                    id = "origin-station",
                    coordinates = Coordinates(0.0, 0.0),
                    availability =
                        baseStatus.stationList.first().availability.copy(
                            freeBikeCount = 5, // non-CRITICAL
                            emptySlotCount = 5,
                        ),
                )
            val destinationStation =
                baseStatus.stationList.first().copy(
                    id = "destination-station",
                    coordinates = destinationCoords,
                    availability =
                        baseStatus.stationList.first().availability.copy(
                            freeBikeCount = 5,
                            emptySlotCount = 5, // non-CRITICAL
                        ),
                )
            val customStatus =
                baseStatus.copy(
                    stationList = listOf(originStation, destinationStation),
                )
            val mobilityRepo = FakeSuccessMobilityRepository(status = customStatus)
            val getMobilityNetworkStatusFlowUseCase = GetMobilityNetworkStatusFlowUseCase(mobilityRepo)
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepo)
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepo)

            // Use backgroundScope so internal flows are properly scoped under runTest
            val bestTripListUseCaseFlow =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                    getMobilityNetworkStatusFlowUseCase = getMobilityNetworkStatusFlowUseCase,
                    getTripDestinationUseCase = getTripDestinationFlowUseCase,
                    scope = this.backgroundScope,
                )

            val setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepo)
            val setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepo)

            val setOptimalTripUseCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = setTripOriginStationUseCase,
                    setTripDestinationStationUseCase = setTripDestinationStationUseCase,
                    get20BestTripListUseCaseFlow = bestTripListUseCaseFlow,
                )

            // Act
            setOptimalTripUseCase()
            advanceUntilIdle()

            // Assert: origin and destination station were set (best trip should beat direct walk)
            val originStationResult = GetTripOriginStationFlowUseCase(locationRepo)().value
            val destStationResult = GetTripDestinationStationFlowUseCase(locationRepo)().value

            assertNotNull(originStationResult, "Expected origin station to be set because best trip should beat direct walk")
            assertNotNull(destStationResult, "Expected destination station to be set because best trip should beat direct walk")
            assertEquals("origin-station", originStationResult.id)
            assertEquals("destination-station", destStationResult.id)
        }
}
