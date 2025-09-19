/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GetCurrentMobilityNetworkStationListFlowUseCaseTest {
    @Test
    fun `invoke returns station list when repository flow emits data`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val expectedStations = dummyMobilityNetworkSingleStation().stationList
                val repo = FakeSuccessMobilityRepository(stationList = expectedStations)

                // Select ANY network so the station flow starts emitting
                SetCurrentMobilityNetworkUseCase(repo)(
                    city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails(
                        id = "net-1",
                        name = "TestNet",
                        location =
                            city.ludos.findmybikes.core.domain.location.entity
                                .Coordinates(0.0, 0.0),
                        city = "City",
                        country = "Country",
                    ),
                )

                val useCase = GetCurrentMobilityNetworkStationListFlowUseCase(repo)

                advanceUntilIdle()
                val result: List<city.ludos.findmybikes.core.mobility.domain.entity.Station> = useCase().first()

                assertEquals(expectedStations, result)
            } finally {
                Dispatchers.resetMain()
            }
        }

    @Test
    fun `invoke returns empty list when repository has no data or fails`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                // Failure fake should yield an empty stream for the station list in the new API.
                val repo = FakeFailureMobilityRepository(exception = RuntimeException("fetch error"))

                val useCase = GetCurrentMobilityNetworkStationListFlowUseCase(repo)

                advanceUntilIdle()
                val result = useCase().first()

                assertTrue(result.isEmpty(), "Expected empty list when repository cannot provide station list")
            } finally {
                Dispatchers.resetMain()
            }
        }
}
