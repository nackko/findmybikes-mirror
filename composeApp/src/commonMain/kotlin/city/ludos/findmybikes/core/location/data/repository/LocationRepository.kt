/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.data.datasource.LocationDataSource
import city.ludos.findmybikes.core.mobility.domain.entity.TripOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LocationRepository(
    private val dataSource: LocationDataSource,
) : LocationRepositoryInterface {
    private val _tripOriginFlow =
        MutableStateFlow<TripOrigin?>(null)

    override val tripOriginFlow: StateFlow<TripOrigin?> = _tripOriginFlow

    override fun setTripOrigin(tripOrigin: TripOrigin?) {
        _tripOriginFlow.value = tripOrigin
    }

    override fun getUserLocationUpdatesFlow(): Flow<Result<Coordinates>> = dataSource.getLocationFlow()
}
