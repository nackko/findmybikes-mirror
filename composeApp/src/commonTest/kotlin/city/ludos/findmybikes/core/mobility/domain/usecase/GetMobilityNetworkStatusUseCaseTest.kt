/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class GetMobilityNetworkStatusUseCaseTest {
    @Test
    fun `invoke returns success when repository returns success`() =
        runTest {
            val expected = dummyMobilityNetworkSingleStation()
            val repo =
                object : MobilityRepositoryInterface {
                    override fun getMontreal(): Flow<Result<MobilityNetwork>> = flowOf(Result.success(expected))
                }
            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)

            val result = useCase().first()

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
        }

    @Test
    fun `invoke returns failure when repository returns failure`() =
        runTest {
            val error = RuntimeException("fetch error")
            val repo =
                object : MobilityRepositoryInterface {
                    override fun getMontreal(): Flow<Result<MobilityNetwork>> = flowOf(Result.failure(error))
                }
            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)

            val result = useCase().first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }
}
