/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import city.ludos.findmybikes.fake.core.mobility.domain.entity.dummyMobilityNetworkSingleStation
import kotlinx.coroutines.flow.MutableStateFlow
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
            val repo =
                object : MobilityRepositoryInterface {
                    override val statusFlow = MutableStateFlow(Result.success(expected))

                    override suspend fun refreshStatus() { /* no-op */ }

                    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.success(emptyList())
                }
            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)

            val result = useCase().first()

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
        }

    @Test
    fun `invoke returns failure when repository statusFlow emits failure`() =
        runTest {
            val error = RuntimeException("fetch error")
            val repo =
                object : MobilityRepositoryInterface {
                    override val statusFlow = MutableStateFlow<Result<MobilityNetworkStatus>>(Result.failure(error))

                    override suspend fun refreshStatus() { /* no-op */ }

                    override suspend fun getNetworkLocationList(): Result<List<MobilityNetworkLocation>> = Result.success(emptyList())
                }
            val useCase = GetMobilityNetworkStatusFlowUseCase(repo)

            val result = useCase().first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }
}
