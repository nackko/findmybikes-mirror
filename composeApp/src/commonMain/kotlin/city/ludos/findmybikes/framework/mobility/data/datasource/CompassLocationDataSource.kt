/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.mobility.data.datasource

import city.ludos.findmybikes.core.common.LocationUpdateException
import city.ludos.findmybikes.core.common.LocationUpdateException.PermissionDenied
import city.ludos.findmybikes.core.common.LocationUpdateException.PermissionDeniedForever
import city.ludos.findmybikes.core.common.entity.Coordinates
import city.ludos.findmybikes.core.mobility.data.datasource.LocationDataSource
import dev.jordond.compass.Priority.HighAccuracy
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.LocationRequest
import dev.jordond.compass.geolocation.TrackingStatus
import dev.jordond.compass.geolocation.isPermissionDenied
import dev.jordond.compass.geolocation.isPermissionDeniedForever
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

class CompassLocationDataSource(
    private val compassClient: Geolocator,
) : LocationDataSource {
    override fun getLocationFlow(): Flow<Result<Coordinates>> =
        compassClient.trackingStatus
            .onStart {
                compassClient.startTracking(
                    request =
                        LocationRequest(
                            priority = HighAccuracy,
                            interval = LOCATION_REQUEST_INTERVAL_MILLIS,
                        ),
                )
            }.map { trackingStatus ->
                when (trackingStatus) {
                    is TrackingStatus.Update -> {
                        Result.success(
                            value =
                                Coordinates(
                                    latitude = trackingStatus.location.coordinates.latitude,
                                    longitude = trackingStatus.location.coordinates.longitude,
                                ),
                        )
                    }

                    is TrackingStatus.Error -> {
                        val error = trackingStatus.cause
                        when {
                            error.isPermissionDeniedForever() -> Result.failure(exception = PermissionDeniedForever)
                            error.isPermissionDenied() -> Result.failure(exception = PermissionDenied)
                            else -> Result.failure(exception = LocationUpdateException.Error(errorMessage = error.message))
                        }
                    }
                    TrackingStatus.Idle -> {
                        Result.failure(exception = LocationUpdateException.NoTracking)
                    }
                    TrackingStatus.Tracking -> Result.failure(exception = LocationUpdateException.Waiting)
                }
            }.distinctUntilChanged()
            .onCompletion { compassClient.stopTracking() }
}

private const val LOCATION_REQUEST_INTERVAL_MILLIS = 3000L
