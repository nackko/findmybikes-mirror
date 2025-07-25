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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class GetMobilityNetworkStatusFlowUseCaseTest {
    @Test
    fun `invoke returns success when repository statusFlow emits success`() =
        runTest {
            val expected = dummyMobilityNetworkSingleStation()
            val repo = FakeSuccessMobilityRepository(status = expected)

            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)
            val result = useCase().first()

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
        }

    @Test
    fun `invoke returns failure when repository statusFlow emits failure`() =
        runTest {
            val error = RuntimeException("fetch error")
            val repo = FakeFailureMobilityRepository(exception = error)

            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)
            val result = useCase().first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }
}
