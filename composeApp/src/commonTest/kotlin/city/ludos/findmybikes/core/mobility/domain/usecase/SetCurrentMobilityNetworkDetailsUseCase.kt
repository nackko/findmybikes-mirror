/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.fake.core.mobility.data.repository.FakeFailureMobilityRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SetCurrentMobilityNetworkDetailsUseCaseTest {
    private val fakeRepo = FakeFailureMobilityRepository(Exception("irrelevant"))
    private val useCase = SetCurrentMobilityNetworkDetailsUseCase(fakeRepo)

    @Test
    fun `invoke stores correct mobilityNetworkDetails in repository and flow`() {
        // precondition: nothing set yet
        assertNull(fakeRepo.currentMobilityNetworkDetailsFlow.value)

        val sample =
            MobilityNetworkDetails(
                id = "net-42",
                name = "Test Network",
                href = "https://example.com",
                location = Coordinates(latitude = 45.0, longitude = -73.0),
                city = "TestCity",
                country = "TestCountry",
            )

        useCase(sample)

        // verify flow and internal state were updated
        assertEquals(sample, fakeRepo.currentMobilityNetworkDetailsFlow.value)
    }
}
