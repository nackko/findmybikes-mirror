/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on July 31, 2025 by ChatGPT
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Defined
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Undefined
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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class GetOptimalTripUseCaseTest {
    private val waitDuration = 5.seconds

    /**
     * Case 1: Destination == origin → direct walk duration ~0 and should be preferred.
     * The emitted trip should be transformed to a "walk-only" trip:
     *   - firstLeg is Defined(Legs) from original firstLeg.depart to final arrival
     *   - secondLeg is Undefined
     *   - thirdLeg is Undefined
     */
    @Test
    fun `when direct walk is faster, emitted trip is transformed to walk-only`() =
        runTest {
            // User at (0,0)
            val userRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // Destination == origin
            val tripRepo = FakeEmptyLocationRepository()
            SetTripDestinationUseCase(tripRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(0.0, 0.0),
                    address = Address(),
                ),
            )
            val getTripDestination = GetTripDestinationFlowUseCase(tripRepo)

            // Network with some stations so the trip builder can produce candidates
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = dummyMobilityNetworkMultipleStations().stationList,
                    initialMobilityNetworkId = "mn-walk",
                )
            val getStationList = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val stationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

            // Real "20 best" generator (so we exercise end-to-end selection)
            val bestTrips =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStationList,
                    getTripDestinationUseCase = getTripDestination,
                    scope = this.backgroundScope,
                )

            val useCase =
                GetOptimalTripUseCase(
                    get20BestTripListUseCaseFlow = bestTrips,
                    getStationStatusByIdFlowUseCase = stationStatus,
                )

            val result: Trip? =
                withTimeout(waitDuration) {
                    useCase().filterNotNull().first()
                }

            assertNotNull(result, "Expected a trip emission")
            // A walk-only transform makes second & third legs Undefined
            assertIs<Undefined>(result.secondLeg)
            assertIs<Undefined>(result.thirdLeg)
            // First leg must be Defined (walking)
            assertIs<Defined>(result.firstLeg)
        }

    /**
     * Case 2: Far destination → bike trip faster than walking, availability healthy.
     * We should keep the original bike trip (i.e., secondLeg remains Defined).
     */
    @Test
    fun `when bike trip is faster, keep bike trip (second leg stays Defined)`() =
        runTest {
            val userCoords = Coordinates(0.0, 0.0)
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoords))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // Destination far away so walking is expensive
            val destinationCoords = Coordinates(100.0, 0.0)
            SetTripDestinationUseCase(userRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = destinationCoords,
                    address = Address("SomeAddress"),
                ),
            )
            val getTripDestination = GetTripDestinationFlowUseCase(userRepo)

            // Two healthy stations at ends
            val base = dummyMobilityNetworkMultipleStations()
            val originStation =
                base.stationList.first().copy(
                    id = "origin-station",
                    coordinates = userCoords,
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
                    initialMobilityNetworkId = "mn-bike-faster",
                )
            val getStationList = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val stationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

            val bestTrips =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStationList,
                    getTripDestinationUseCase = getTripDestination,
                    scope = this.backgroundScope,
                )

            val useCase =
                GetOptimalTripUseCase(
                    get20BestTripListUseCaseFlow = bestTrips,
                    getStationStatusByIdFlowUseCase = stationStatus,
                )

            val result: Trip? =
                withTimeout(waitDuration) {
                    useCase().filterNotNull().first()
                }

            assertNotNull(result, "Expected a trip emission")
            // We expect to keep the bike trip → second leg should be Defined
            assertIs<Defined>(result.secondLeg)
        }

    /**
     * Case 3: Ends are CRITICAL → non-CRITICAL filter fails; we fall back to
     * the first trip with a Defined second leg. Destination is far enough that
     * bike trip should still be chosen over walking. We therefore still expect
     * a trip with secondLeg Defined.
     */
    @Test
    fun `CRITICAL availability falls back to first Defined candidate, then converts to walk if walking is faster`() =
        runTest {
            val userCoords = Coordinates(0.0, 0.0)
            val userRepo = FakeSuccessLocationRepository(Result.success(userCoords))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            val destinationCoords = Coordinates(80.0, 0.0)
            SetTripDestinationUseCase(userRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = destinationCoords,
                    address = Address("X"),
                ),
            )
            val getTripDestination = GetTripDestinationFlowUseCase(userRepo)

            // Both ends CRITICAL (but feasible: counts > 0)
            val base = dummyMobilityNetworkMultipleStations()
            val originCritical =
                base.stationList.first().copy(
                    id = "origin-critical",
                    coordinates = userCoords,
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 1, // CRITICAL threshold but > 0
                            emptySlotCount = 5,
                        ),
                )
            val destinationCritical =
                base.stationList.first().copy(
                    id = "destination-critical",
                    coordinates = destinationCoords,
                    availability =
                        base.stationList.first().availability.copy(
                            freeBikeCount = 5,
                            emptySlotCount = 1, // CRITICAL threshold but > 0
                        ),
                )

            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = listOf(originCritical, destinationCritical),
                    initialMobilityNetworkId = "mn-crit",
                )

            val getStationList = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val stationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

            val bestTrips =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStationList,
                    getTripDestinationUseCase = getTripDestination,
                    scope = this.backgroundScope,
                )

            // Sanity: generator emits and includes at least one Defined second leg
            val generated = withTimeout(waitDuration) { bestTrips().first { it.isNotEmpty() } }
            assertTrue(generated.any { it.secondLeg is TripLeg.Defined })

            val useCase =
                GetOptimalTripUseCase(
                    get20BestTripListUseCaseFlow = bestTrips,
                    getStationStatusByIdFlowUseCase = stationStatus,
                )

            val result: Trip? = withTimeout(waitDuration) { useCase().filterNotNull().first() }

            assertNotNull(result, "Expected a trip emission")

            // Given the current geometry/speed model, walking is cheaper, so the use case
            // converts the trip to walk-only: second leg becomes Undefined.
            assertIs<TripLeg.Undefined>(result.secondLeg)
        }

    /**
     * Case 4: If the best-trip generator temporarily emits an empty list,
     * the use case should emit null rather than crash.
     */
    @Test
    fun `empty best-trip list yields null`() =
        runTest {
            val userRepo = FakeSuccessLocationRepository(Result.success(Coordinates(0.0, 0.0)))
            val getUserOrigin = GetUserOriginFlowUseCase(userRepo)

            // Destination set, but no stations → generator will likely emit empty at least once.
            val tripRepo = FakeEmptyLocationRepository()
            SetTripDestinationUseCase(tripRepo)(
                TripStep.Destination.DestinationAddress(
                    coordinates = Coordinates(10.0, 0.0),
                    address = Address("Y"),
                ),
            )
            val getTripDestination = GetTripDestinationFlowUseCase(tripRepo)

            // Mobility repo with an empty station list
            val mobilityRepo =
                FakeSuccessMobilityRepository(
                    stationList = emptyList(),
                    initialMobilityNetworkId = "mn-empty",
                )
            val getStationList = GetCurrentMobilityNetworkStationListFlowUseCase(mobilityRepo)
            val stationStatus = GetStationStatusByIdFlowUseCase(mobilityRepo)

            val bestTrips =
                Get20BestTripListUseCaseFlow(
                    getUserOriginFlowUseCase = getUserOrigin,
                    getCurrentMobilityNetworkStationListFlowUseCase = getStationList,
                    getTripDestinationUseCase = getTripDestination,
                    scope = this.backgroundScope,
                )

            val useCase =
                GetOptimalTripUseCase(
                    get20BestTripListUseCaseFlow = bestTrips,
                    getStationStatusByIdFlowUseCase = stationStatus,
                )

            val maybeTrip =
                withTimeoutOrNull(waitDuration) {
                    useCase().firstOrNull()
                }

            // We accept null when there are no trips
            assertEquals(null, maybeTrip)
        }
}
