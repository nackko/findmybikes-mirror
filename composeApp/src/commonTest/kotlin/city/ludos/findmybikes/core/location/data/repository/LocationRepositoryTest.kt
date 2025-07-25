/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.TripOrigin
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeLocationDataSource
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LocationRepositoryTest {
    @Test
    fun `userLocationFlow emits values from dataSource`() =
        runTest {
            val expected = Result.success(Coordinates(1.0, 2.0))
            val fakeDataSource = FakeLocationDataSource(flowOf(expected))
            val repository = LocationRepository(fakeDataSource, this)

            val actual = repository.userLocationFlow.first()
            assertEquals(expected, actual)
        }

    @Test
    fun `userLocationFlow replays last emitted value`() =
        runTest {
            val expected = Result.success(Coordinates(3.0, 4.0))
            val fakeDataSource = FakeLocationDataSource(flowOf(expected))
            val repository = LocationRepository(fakeDataSource, this)

            val first = repository.userLocationFlow.first()
            val second = repository.userLocationFlow.first()

            assertEquals(expected, first)
            assertEquals(expected, second)
        }

    @Test
    fun `tripOriginFlow emits default null value`() =
        runTest {
            val fakeDataSource = FakeLocationDataSource(emptyFlow())
            val repository = LocationRepository(fakeDataSource, this)

            assertEquals(null, repository.tripOriginFlow.value)
        }

    @Test
    fun `tripOriginFlow updates value when set`() =
        runTest {
            val fakeDataSource = FakeLocationDataSource(emptyFlow())
            val repository = LocationRepository(fakeDataSource, this)

            val origin = TripOrigin("station-id", Coordinates(514.0, 666.0))
            repository.setTripOrigin(origin)

            assertEquals(origin, repository.tripOriginFlow.value)
        }
}
