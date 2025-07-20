/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.datasource

import dev.jordond.compass.Priority
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.GeolocatorResult
import dev.jordond.compass.geolocation.LocationRequest
import dev.jordond.compass.geolocation.TrackingStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first

internal class FakeGeolocator(
    trackingStatusFlow: Flow<TrackingStatus> = emptyFlow(),
    private val onStartTracking: (LocationRequest) -> Unit = {},
    private val onStopTracking: () -> Unit = {},
) : Geolocator {
    override val trackingStatus: Flow<TrackingStatus> = trackingStatusFlow

    override suspend fun lastLocation(priority: Priority): GeolocatorResult = throw NotImplementedError("Not needed for this test")

    override suspend fun lastLocation(request: LocationRequest): GeolocatorResult = throw NotImplementedError("Not needed for this test")

    override suspend fun isAvailable(): Boolean = throw NotImplementedError("Not needed for this test")

    override suspend fun current(priority: Priority): GeolocatorResult = throw NotImplementedError("Not needed for this test")

    override suspend fun current(request: LocationRequest): GeolocatorResult = throw NotImplementedError("Not needed for this test")

    override fun track(request: LocationRequest): Flow<TrackingStatus> = throw NotImplementedError("Not needed for this test")

    override suspend fun startTracking(request: LocationRequest): TrackingStatus {
        onStartTracking(request)
        return trackingStatus.first()
    }

    override fun stopTracking() {
        onStopTracking()
    }
}
