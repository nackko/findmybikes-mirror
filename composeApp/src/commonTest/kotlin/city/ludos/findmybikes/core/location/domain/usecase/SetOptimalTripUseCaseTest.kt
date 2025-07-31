/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by ChatGPT.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.fake.core.location.data.repository.FakeEmptyLocationRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkMultipleStations
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SetOptimalTripUseCaseTest {
    private val mobilityRepo =
        FakeSuccessMobilityRepository(status = dummyMobilityNetworkMultipleStations())
    private val getStatus = GetMobilityNetworkStatusFlowUseCase(mobilityRepo)

    /** 1) No matching search result → nothing is set. */
    @Test
    fun `no matching search id leaves all trip steps null`() =
        runTest {
            val tripRepo = FakeEmptyLocationRepository()
            val searchRepo =
                FakeEmptyLocationRepository(
                    initialSearchResult =
                        Result.success(
                            listOf(
                                SearchResult(
                                    id = "other",
                                    coordinates = Coordinates(0.0, 0.0),
                                    name = "Nope",
                                    address =
                                        Address(
                                            houseNumber = "Nada",
                                        ),
                                ),
                            ),
                        ),
                )

            val uc =
                SetOptimalTripUseCase(
                    getSearchResultFlowUseCase = GetSearchResultFlowUseCase(searchRepo),
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(tripRepo),
                    setTripDestinationUseCase = SetTripDestinationUseCase(tripRepo),
                )

            uc("dest", TripStep.OriginUser(Coordinates(0.0, 0.0)))

            assertNull(GetTripOriginStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationFlowUseCase(tripRepo)().value)
        }

    /** 2) Insufficient stations (<2) → no candidate pair → nothing is set. */
    @Test fun `insufficient stations yields no trip steps`() =
        runTest {
            val loneMobilityRepo =
                FakeSuccessMobilityRepository(
                    status =
                        dummyMobilityNetworkMultipleStations()
                            .copy(stationList = listOf(dummyMobilityNetworkMultipleStations().stationList.first())),
                )
            val loneStatus = GetMobilityNetworkStatusFlowUseCase(loneMobilityRepo)

            val tripRepo = FakeEmptyLocationRepository()
            val search =
                SearchResult(
                    id = "dest",
                    coordinates = Coordinates(10.0, 10.0),
                    name = "Far",
                    address =
                        Address(
                            houseNumber = "Away",
                        ),
                )
            val searchRepo = FakeEmptyLocationRepository(initialSearchResult = Result.success(listOf(search)))

            val uc =
                SetOptimalTripUseCase(
                    getSearchResultFlowUseCase = GetSearchResultFlowUseCase(searchRepo),
                    getMobilityNetworkStatusFlowUseCase = loneStatus,
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(tripRepo),
                    setTripDestinationUseCase = SetTripDestinationUseCase(tripRepo),
                )

            uc("dest", TripStep.OriginUser(Coordinates(0.0, 0.0)))

            assertNull(GetTripOriginStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationFlowUseCase(tripRepo)().value)
        }

    /** 3) Candidate pair exists but direct walk is faster → only destination is set. */
    @Test fun `direct walk faster sets only destination`() =
        runTest {
            val tripRepo = FakeEmptyLocationRepository()
            val search =
                SearchResult(
                    id = "dest",
                    coordinates = Coordinates(0.1, 0.1), // very close
                    name = "Near",
                    address = Address(houseNumber = "Close"),
                )
            val searchRepo = FakeEmptyLocationRepository(initialSearchResult = Result.success(listOf(search)))

            val uc =
                SetOptimalTripUseCase(
                    getSearchResultFlowUseCase = GetSearchResultFlowUseCase(searchRepo),
                    getMobilityNetworkStatusFlowUseCase = getStatus,
                    setTripOriginStationUseCase = SetTripOriginStationUseCase(tripRepo),
                    setTripDestinationStationUseCase = SetTripDestinationStationUseCase(tripRepo),
                    setTripDestinationUseCase = SetTripDestinationUseCase(tripRepo),
                )

            uc("dest", TripStep.OriginUser(Coordinates(0.0, 0.0)))

            // origin & dest‐station skipped, but final destination is set:
            assertNull(GetTripOriginStationFlowUseCase(tripRepo)().value)
            assertNull(GetTripDestinationStationFlowUseCase(tripRepo)().value)
            val finalDest = GetTripDestinationFlowUseCase(tripRepo)().value
            assertNotNull(finalDest)
            assertEquals("Near", finalDest.name)
            assertEquals("Close ", finalDest.address)
        }
}
