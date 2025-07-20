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
import kotlinx.coroutines.flow.Flow

class LocationRepository(
    private val dataSource: LocationDataSource,
) : LocationRepositoryInterface {
    override fun getUserLocationUpdatesFlow(): Flow<Result<Coordinates>> = dataSource.getLocationFlow()
}
