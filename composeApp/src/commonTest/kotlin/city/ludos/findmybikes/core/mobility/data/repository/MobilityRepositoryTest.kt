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
    @Test
    fun `getMontreal returns mapped domain on success`() =
        runTest {
            val dto = dummyMobilityNetworkStatusResponseDto()
            val expected = dto.toDomain()
            val repo = MobilityRepository(FakeSuccessMobilityDataSource(dto))

            val result = repo.getMontreal().first()

            assertTrue(result.isSuccess)
            assertEquals(expected, result.getOrNull())
        }

    @Test
    fun `getMontreal propagates dataSource failure`() =
        runTest {
            val error = RuntimeException("network down")
            val repo = MobilityRepository(FakeFailureMobilityDataSource(error))

            val result = repo.getMontreal().first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }

    @Test
    fun `getMontreal wraps thrown exception as failure`() =
        runTest {
            val error = IllegalStateException("boom!")
            val repo = MobilityRepository(FakeThrowingMobilityDataSource(error))

            val result = repo.getMontreal().first()

            assertTrue(result.isFailure)
            assertSame(error, result.exceptionOrNull())
        }

    @Test
    fun `getMontreal returns failure when mapper throws`() =
        runTest {
            val dto = dummyMobilityNetworkStatusResponseDto()
            val badMapper: (MobilityNetworkStatusResponseDto) -> MobilityNetwork = {
                throw IllegalArgumentException("bad mapping")
            }
            val repo = MobilityRepository(FakeSuccessMobilityDataSource(dto), mapper = badMapper)

            val result = repo.getMontreal().first()

            assertTrue(result.isFailure)
            assertEquals("bad mapping", result.exceptionOrNull()?.message)
        }
}
