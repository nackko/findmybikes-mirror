/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeSuccessMobilityRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class SetCurrentMobilityNetworkDetailsUseCaseTest {
    @Test
    fun `invoke stores correct mobility network id and details are exposed by flow`() =
        runTest {
            val dispatcher = StandardTestDispatcher(testScheduler)
            Dispatchers.setMain(dispatcher)
            try {
                val sample =
                    MobilityNetworkDetails(
                        id = "net-42",
                        name = "Test Network",
                        location = Coordinates(latitude = 45.0, longitude = -73.0),
                        city = "TestCity",
                        country = "TestCountry",
                    )

                // Use success fake so details flow can resolve from the id
                val repo =
                    FakeSuccessMobilityRepository(
                        stationList = emptyList(),
                        networkList = listOf(sample),
                    )
                val useCase = SetCurrentMobilityNetworkUseCase(repo)

                // Act
                useCase(sample)
                advanceUntilIdle()

                // Assert: repository exposes the id and resolves details via its flow API
                val gotId = repo.currentMobilityNetworkIdFlow.first()
                val gotDetails = repo.currentMobilityNetworkDetailsFlow.first()

                assertEquals("net-42", gotId)
                assertEquals(sample, gotDetails)
            } finally {
                Dispatchers.resetMain()
            }
        }
}
