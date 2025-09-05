/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.device.location.datasource

import city.ludos.findmybikes.core.domain.UserLocationUpdateException
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import dev.jordond.compass.Priority
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.LocationRequest
import dev.jordond.compass.geolocation.TrackingStatus
import dev.jordond.compass.geolocation.isPermissionDenied
import dev.jordond.compass.geolocation.isPermissionDeniedForever
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion

class CompassUserLocationDataSource(
    private val compassClient: Geolocator,
) : UserLocationDataSource {
    override fun getLocationFlow(): Flow<Result<Coordinates>> =
        compassClient.trackingStatus
            .map { trackingStatus ->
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
                            error.isPermissionDeniedForever() ->
                                Result.failure(
                                    exception = UserLocationUpdateException.PermissionDeniedForever,
                                )
                            error.isPermissionDenied() -> Result.failure(exception = UserLocationUpdateException.PermissionDenied)
                            else -> Result.failure(exception = UserLocationUpdateException.Error(errorMessage = error.message))
                        }
                    }
                    TrackingStatus.Idle -> {
                        Result.failure(exception = UserLocationUpdateException.NoTracking)
                    }
                    TrackingStatus.Tracking -> Result.failure(exception = UserLocationUpdateException.Waiting)
                }
            }.distinctUntilChanged()
            .onCompletion { compassClient.stopTracking() }

    override suspend fun startLocationUpdate(intervalMillis: Long) {
        compassClient.startTracking(
            request =
                LocationRequest(
                    priority = Priority.HighAccuracy,
                    interval = intervalMillis,
                ),
        )
    }
}
