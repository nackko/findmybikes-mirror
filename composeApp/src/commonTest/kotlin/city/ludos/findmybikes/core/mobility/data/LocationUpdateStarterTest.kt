/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data

import city.ludos.findmybikes.fake.core.mobility.data.datasource.FakeLocationDataSource
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocationUpdateStarterTest {
    @Test
    fun `startLocationUpdate delegates to dataSource with correct parameter`() =
        runTest {
            // Arrange
            var startLocationUpdateCalled = false
            var receivedInterval = -1L
            val fakeDataSource =
                FakeLocationDataSource(emptyFlow(), startLocationSpyLambda = { interval ->
                    startLocationUpdateCalled = true
                    receivedInterval = interval
                })
            val starter = LocationUpdateStarter(fakeDataSource)

            // Act
            starter.startLocationUpdate(514L)

            // Assert
            assertEquals(514L, receivedInterval)
            assertTrue(startLocationUpdateCalled, "Expected to start locationUpdate")
        }
}
