/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SetCurrentMobilityNetworkIdUseCaseTest {
    private class FakeTrackingMobilityRepository : MobilityRepositoryInterface {
        private val _currentMobilityNetworkIdFlow = MutableStateFlow<String?>(null)
        override val currentMobilityNetworkIdFlow: StateFlow<String?> = _currentMobilityNetworkIdFlow

        var receivedNetworkId: String? = null

        override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
            receivedNetworkId = mobilityNetworkId
            _currentMobilityNetworkIdFlow.value = mobilityNetworkId
        }

        // Other interface members not needed for this test
        override val statusFlow get() = error("Not used in this test")

        override suspend fun getStatus(mobilityNetworkId: String?) = error("Not used in this test")

        override suspend fun getNetworkLocationList() = error("Not used in this test")
    }

    class SetCurrentMobilityNetworkIdUseCaseTest {
        @Test
        fun `invoke stores correct mobilityNetworkId in repository and flow`() {
            val fakeRepo = FakeTrackingMobilityRepository()
            val useCase = SetCurrentMobilityNetworkIdUseCase(fakeRepo)

            assertNull(fakeRepo.receivedNetworkId)
            assertNull(fakeRepo.currentMobilityNetworkIdFlow.value)

            val testId = "net-42"
            useCase(testId)

            assertEquals(testId, fakeRepo.receivedNetworkId)
            assertEquals(testId, fakeRepo.currentMobilityNetworkIdFlow.value)
        }
    }
}
