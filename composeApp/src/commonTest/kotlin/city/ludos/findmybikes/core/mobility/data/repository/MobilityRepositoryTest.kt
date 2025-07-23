/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.repository

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.fake.core.mobility.data.datasource.dto.dummyMobilityNetworkStatusResponseDto
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeFailureMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeSuccessMobilityDataSource
import city.ludos.findmybikes.fake.mobility.data.datasource.FakeThrowingMobilityDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class MobilityRepositoryTest {
    @Test fun `refreshStatus publishes mapped domain on success`() =
        runTest {
            val dto = dummyMobilityNetworkStatusResponseDto()
            val expected = dto.toDomain()
            val repo =
                MobilityRepository(
                    FakeSuccessMobilityDataSource(dto),
                    scope = this,
                )

            repo.refreshStatus()
            val result = repo.statusFlow.first()

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
        }

    @Test fun `refreshStatus publishes failure on dataSource failure`() =
        runTest {
            val error = RuntimeException("network down")
            val repo =
                MobilityRepository(
                    FakeFailureMobilityDataSource(error),
                    scope = this,
                )

            repo.refreshStatus()
            val result = repo.statusFlow.first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }

    @Test fun `refreshStatus wraps thrown exception as failure`() =
        runTest {
            val error = IllegalStateException("boom!")
            val repo =
                MobilityRepository(
                    FakeThrowingMobilityDataSource(error),
                    scope = this,
                )

            repo.refreshStatus()
            val result = repo.statusFlow.first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }

    @Test fun `refreshStatus publishes failure when mapper throws`() =
        runTest {
            val dto = dummyMobilityNetworkStatusResponseDto()
            val badMap: (MobilityNetworkStatusResponseDto) -> MobilityNetwork = {
                throw IllegalArgumentException("bad mapping")
            }
            val repo =
                MobilityRepository(
                    dataSource = FakeSuccessMobilityDataSource(dto),
                    scope = this,
                    mapper = badMap,
                )

            repo.refreshStatus()
            val result = repo.statusFlow.first()

            assertTrue(result.isFailure)
            assertEquals("bad mapping", result.exceptionOrNull()?.message)
        }
}
