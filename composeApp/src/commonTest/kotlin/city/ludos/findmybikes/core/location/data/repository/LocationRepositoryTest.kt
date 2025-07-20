/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.fake.core.location.data.datasource.FakeLocationDataSource
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class LocationRepositoryTest {
    @Test
    fun `getLocationFlow delegates to dataSource`() =
        runTest {
            // Arrange
            val coordinates = Coordinates(latitude = 45.5, longitude = -73.6)
            val expectedFlow = flowOf(Result.success(coordinates))
            val fakeDataSource = FakeLocationDataSource(expectedFlow)
            val repository = LocationRepository(fakeDataSource)

            // Act
            val result = repository.getUserLocationUpdatesFlow()

            // Assert
            assertEquals(expectedFlow, result)
        }

    @Test
    fun `getLocationFlow delegates failure from dataSource`() =
        runTest {
            // Arrange
            val exception = RuntimeException("Location error")
            val expectedFlow = flowOf(Result.failure<Coordinates>(exception))
            val fakeDataSource = FakeLocationDataSource(expectedFlow)
            val repository = LocationRepository(fakeDataSource)

            // Act
            val result = repository.getUserLocationUpdatesFlow()

            // Assert
            assertEquals(expectedFlow, result)
        }

    @Test
    fun `getLocationFlow delegates empty flow from dataSource`() =
        runTest {
            // Arrange
            val expectedFlow = emptyFlow<Result<Coordinates>>()
            val fakeDataSource = FakeLocationDataSource(expectedFlow)
            val repository = LocationRepository(fakeDataSource)

            // Act
            val result = repository.getUserLocationUpdatesFlow()

            // Assert
            assertEquals(expectedFlow, result)
        }
}
