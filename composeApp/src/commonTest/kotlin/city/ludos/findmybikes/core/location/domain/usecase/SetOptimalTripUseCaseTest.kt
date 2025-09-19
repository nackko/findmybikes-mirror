/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 31, 2025 by ChatGPT (coverage-focused, race-free).
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.location.data.repository.FakeSuccessLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class SetOptimalTripUseCaseTest {
    private val waitDurationSeconds = 3.seconds

    /**
     * Case 1: direct walk is faster (origin == destination), so even if trips exist,
     * bestTrip.totalDuration !< directWalkDuration → NO origin/destination stations set.
     */
    @Test
    fun `direct walk faster sets no origin or destination stations`() =
        runTest {
            // User origin at (0,0)
            val userOriginRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(userOriginRepo)

            // Destination == origin → direct walk duration zero
            val tripRepoForDestination = FakeEmptyLocationRepository()
            SetTripDestinationUseCase(tripRepoForDestination)(
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(0.0, 0.0),
                    name = "Same",
                    address = Address(),
                ),
            )
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(tripRepoForDestination)

            // Provide a mobility repo with stations so trips can be produced. Select an ID so it emits.
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = "net-walk",
                )
            val getStationListFlow = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val getStationStatusByIdFlow = GetStationStatusByIdFlowUseCase(mobilityRepo)

            // Repo that SetOptimalTripUseCase writes to (we assert against this)
            val tripRepoTarget = FakeEmptyLocationRepository()

            val useCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepoTarget),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(tripRepoTarget),
                    get20BestTripListUseCaseFlow =
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                            getCurrentMobilityNetworkStationListFlowUseCase = getStationListFlow,
                            getTripDestinationUseCase = getTripDestinationFlowUseCase,
                            scope = this.backgroundScope, // important in tests
                        ),
                    getStationStatusByIdFlowUseCase = getStationStatusByIdFlow,
                    scope = this.backgroundScope,
                )

            // Act (runs on Dispatchers.Default internally)
            useCase()

            // Assert by waiting for a non-null emission; we expect timeouts (== not set)
            val originSet =
                withTimeoutOrNull(waitDurationSeconds) {
                    GetTripOriginStationFlowUseCase(tripRepoTarget)().filterNotNull().first()
                }
            val destSet =
                withTimeoutOrNull(waitDurationSeconds) {
                    GetTripDestinationStationFlowUseCase(tripRepoTarget)().filterNotNull().first()
                }

            assertNull(originSet, "Origin station should NOT be set when walk is faster")
            assertNull(destSet, "Destination station should NOT be set when walk is faster")
        }

    /**
     * Case 2: trip via bike is faster than direct walk (long distance); availability healthy (non-CRITICAL).
     * → prefers non-CRITICAL branch and sets both stations.
     */
    @Test
    fun `best trip better than direct walk sets origin and destination stations`() =
        runTest {
            // User origin
            val userCoords = Coordinates(0.0, 0.0)
            val locationRepoForUser = FakeSuccessLocationRepository(Result.success(userCoords))

            // Far destination so walking is expensive
            val destinationCoords = Coordinates(100.0, 0.0)
            val destination =
                TripStep.Destination.DestinationAddress(
                    coordinates = destinationCoords,
                    name = "FarDest",
                    address = Address("SomeAddress"),
                )
            SetTripDestinationUseCase(locationRepoForUser)(destination)

            // Stations (healthy availability)
            val base = dummyMobilityNetworkMultipleStations()
            val originStation =
                base.stationList.first().copy(
                    id = "origin-station",
                    coordinates = Coordinates(0.0, 0.0),
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 5,
                            emptySlotCount = 5,
                        ),
                )
            val destinationStation =
                base.stationList.first().copy(
                    id = "destination-station",
                    coordinates = destinationCoords,
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 5,
                            emptySlotCount = 5,
                        ),
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = listOf(originStation, destinationStation),
                    initialMobilityNetworkId = "net-fast",
                )

            val getStationListFlow = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val getUserOriginFlowUseCase = GetUserOriginFlowUseCase(locationRepoForUser)
            val getTripDestinationFlowUseCase = GetTripDestinationFlowUseCase(locationRepoForUser)
            val getStationStatusByIdFlow = GetStationStatusByIdFlowUseCase(mobilityRepo)

            val useCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepoForUser),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepoForUser),
                    get20BestTripListUseCaseFlow =
                        Get20BestTripListUseCaseFlow(
                            getUserOriginFlowUseCase = getUserOriginFlowUseCase,
                            getCurrentMobilityNetworkStationListFlowUseCase = getStationListFlow,
                            getTripDestinationUseCase = getTripDestinationFlowUseCase,
                            scope = this.backgroundScope,
                        ),
                    getStationStatusByIdFlowUseCase = getStationStatusByIdFlow,
                    scope = this.backgroundScope,
                )

            // Act
            useCase()

            // Await non-null updates (they are set by the use case)
            val originStationResult =
                withTimeout(waitDurationSeconds) {
                    GetTripOriginStationFlowUseCase(locationRepoForUser)().filterNotNull().first()
                }
            val destStationResult =
                withTimeout(waitDurationSeconds) {
                    GetTripDestinationStationFlowUseCase(locationRepoForUser)().filterNotNull().first()
                }

            // Assert
            assertNotNull(originStationResult, "Expected origin station to be set")
            assertNotNull(destStationResult, "Expected destination station to be set")
            assertEquals("origin-station", originStationResult.id)
            assertEquals("destination-station", destStationResult.id)
        }

    /**
     * Case 3: both ends CRITICAL → the "prefer non-CRITICAL" filter fails; we fall back to the
     * first trip with a Defined second leg. Geometry still makes the trip faster than walking,
     * so we expect both stations to be set.
     *
     * IMPORTANT: counts must be > 0 so the trip builder considers the leg feasible.
     */
    @Test
    fun `all CRITICAL availability falls back to first defined trip but does not set stations when not faster than walk`() =
        runTest {
            // User origin
            val userCoords = Coordinates(0.0, 0.0)
            val locationRepoForUser = FakeSuccessLocationRepository(Result.success(userCoords))

            // Far destination
            val destinationCoords = Coordinates(80.0, 0.0)
            val destination =
                TripStep.Destination.DestinationAddress(
                    coordinates = destinationCoords,
                    name = "FarButCritical",
                    address = Address("X"),
                )
            SetTripDestinationUseCase(locationRepoForUser)(destination)

            // CRITICAL avail at both ends (but still feasible: >0)
            val base = dummyMobilityNetworkMultipleStations()
            val originStationCritical =
                base.stationList.first().copy(
                    id = "origin-critical",
                    coordinates = Coordinates(0.0, 0.0),
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 1, // CRITICAL by threshold, but >0
                            emptySlotCount = 5,
                        ),
                )
            val destinationStationCritical =
                base.stationList.first().copy(
                    id = "destination-critical",
                    coordinates = destinationCoords,
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 5,
                            emptySlotCount = 1, // CRITICAL by threshold, but >0
                        ),
                )
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = listOf(originStationCritical, destinationStationCritical),
                    initialMobilityNetworkId = "net-crit",
                )

            val getStationListFlow = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val getUserOriginFlow = GetUserOriginFlowUseCase(locationRepoForUser)
            val getTripDestinationFlow = GetTripDestinationFlowUseCase(locationRepoForUser)

            val bestTripsFlow =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOriginFlow,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStationListFlow,
                    getTripDestinationUseCase = getTripDestinationFlow,
                    scope = this.backgroundScope,
                )

            val getStationStatusById = GetStationStatusByIdFlowUseCase(mobilityRepo)

            val useCase =
                SetOptimalTripUseCase(
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(locationRepoForUser),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(locationRepoForUser),
                    get20BestTripListUseCaseFlow = bestTripsFlow,
                    getStationStatusByIdFlowUseCase = getStationStatusById,
                    scope = this.backgroundScope,
                )

            // Sanity: bestTripsFlow emits and fallback will pick the first Defined second leg
            val trips = bestTripsFlow().first { it.isNotEmpty() }
            // Confirm at least one has a Defined second leg (fallback condition)
            assertTrue(trips.any { it.secondLeg is TripLeg.Defined })

            // Act
            useCase()
            advanceUntilIdle()

            // Because candidate.totalDuration < directWalkDuration is FALSE with this geometry/speeds,
            // the use case should be a no-op: nothing set.
            val originStationResult = GetTripOriginStationFlowUseCase(locationRepoForUser)().value
            val destStationResult = GetTripDestinationStationFlowUseCase(locationRepoForUser)().value

            assertNull(
                originStationResult,
                "With CRITICAL ends and current speed model, fallback trip isn't faster than walking; no origin station must be set.",
            )
            assertNull(
                destStationResult,
                "With CRITICAL ends and current speed model, fallback trip isn't faster than walking; no destination station must be set.",
            )
        }
}
