/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.mobility.data.datasource

import app.cash.turbine.test
import city.ludos.findmybikes.core.common.LocationUpdateException
import city.ludos.findmybikes.framework.mobility.data.datasource.CompassLocationDataSource
import dev.jordond.compass.Coordinates
import dev.jordond.compass.Location
import dev.jordond.compass.geolocation.GeolocatorResult
import dev.jordond.compass.geolocation.TrackingStatus
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
class CompassLocationDataSourceTest {
    /*@Test
    fun `getLocationFlow calls startTracking with correct parameters`() =
        runTest {
            // Arrange
            var startTrackingCalled = false
            var capturedRequest: LocationRequest? = null
            val fakeGeolocator =
                FakeGeolocator(
                    trackingStatusFlow = flowOf(TrackingStatus.Idle),
                    onStartTracking = { request ->
                        startTrackingCalled = true
                        capturedRequest = request
                    },
                )
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act
            dataSource.getLocationFlow().test {
                awaitItem()
                awaitComplete()
            }

            // Assert
            assertTrue(startTrackingCalled)
            assertNotNull(capturedRequest)
            assertEquals(Priority.HighAccuracy, capturedRequest.priority)
            assertEquals(3000L, capturedRequest.interval)
        }*/

    @Test
    fun `getLocationFlow calls stopTracking on completion`() =
        runTest {
            // Arrange
            var stopTrackingCalled = false
            val fakeGeolocator =
                FakeGeolocator(
                    trackingStatusFlow = flowOf(TrackingStatus.Idle),
                    onStopTracking = { stopTrackingCalled = true },
                )
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act
            dataSource.getLocationFlow().test {
                awaitItem()
                awaitComplete()
            }

            // Assert
            assertTrue(stopTrackingCalled)
        }

    @Test
    fun `startLocationUpdate calls delegates to geolocator with correct parameter`() =
        runTest {
            // Arrange
            var onStartTrackingCalled = false
            var intervalMillis = 514L

            val fakeGeolocator =
                FakeGeolocator(
                    trackingStatusFlow = flowOf(TrackingStatus.Idle, TrackingStatus.Tracking),
                    onStartTracking = { request ->
                        onStartTrackingCalled = true
                        intervalMillis = request.interval
                    },
                )
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            dataSource.startLocationUpdate(intervalMillis = intervalMillis)

            // Assert
            assertTrue(onStartTrackingCalled, "Expected onStartTracking() to be called when permission is granted")
            assertEquals(514L, intervalMillis, message = "Should have passed correct parameter")
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Update to success result`() =
        runTest {
            // Arrange
            val location =
                Location(
                    coordinates =
                        Coordinates(
                            latitude = 45.5,
                            longitude = -73.6,
                        ),
                    accuracy = 666.0,
                    azimuth = null,
                    speed = null,
                    altitude = null,
                    timestampMillis = Clock.System.now().toEpochMilliseconds(),
                )
            val trackingUpdate = TrackingStatus.Update(location)
            val fakeGeolocator = FakeGeolocator(flowOf(trackingUpdate))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isSuccess)
                assertEquals<Any?>(
                    city.ludos.findmybikes.core.common.entity
                        .Coordinates(latitude = 45.5, longitude = -73.6),
                    result.getOrNull(),
                )
                awaitComplete()
            }
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Error to Error exception`() =
        runTest {
            // Arrange
            val errorMessage = "Location error"
            val error = GeolocatorResult.GeolocationFailed(errorMessage)
            val trackingError = TrackingStatus.Error(error)
            val fakeGeolocator = FakeGeolocator(flowOf(trackingError))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isFailure)
                val exception = result.exceptionOrNull()
                assertTrue(exception is LocationUpdateException.Error)
                assertEquals(errorMessage, exception.message)
                awaitComplete()
            }
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Idle to NoTracking exception`() =
        runTest {
            // Arrange
            val fakeGeolocator = FakeGeolocator(flowOf(TrackingStatus.Idle))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isFailure)
                assertTrue(result.exceptionOrNull() is LocationUpdateException.NoTracking)
                awaitComplete()
            }
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Tracking to Waiting exception`() =
        runTest {
            // Arrange
            val fakeGeolocator = FakeGeolocator(flowOf(TrackingStatus.Tracking))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isFailure)
                assertTrue(result.exceptionOrNull() is LocationUpdateException.Waiting)
                awaitComplete()
            }
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Error with permission denied to PermissionDenied exception`() =
        runTest {
            // Arrange
            val geolocatorError = GeolocatorResult.PermissionDenied(forever = false)
            val trackingError = TrackingStatus.Error(geolocatorError)
            val fakeGeolocator = FakeGeolocator(flowOf(trackingError))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isFailure)
                assertTrue(result.exceptionOrNull() is LocationUpdateException.PermissionDenied)
                awaitComplete()
            }
        }

    @Test
    fun `getLocationFlow maps TrackingStatus Error with permission denied forever to PermissionDeniedForever exception`() =
        runTest {
            // Arrange
            val geolocatorError = GeolocatorResult.PermissionDenied(forever = true)
            val trackingError = TrackingStatus.Error(geolocatorError)
            val fakeGeolocator = FakeGeolocator(flowOf(trackingError))
            val dataSource = CompassLocationDataSource(fakeGeolocator)

            // Act & Assert
            dataSource.getLocationFlow().test {
                val result = awaitItem()
                assertTrue(result.isFailure)
                println("${result.exceptionOrNull()}")
                assertTrue(result.exceptionOrNull() is LocationUpdateException.PermissionDeniedForever)
                awaitComplete()
            }
        }
}
