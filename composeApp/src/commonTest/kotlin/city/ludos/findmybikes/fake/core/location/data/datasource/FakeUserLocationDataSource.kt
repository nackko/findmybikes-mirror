/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import kotlinx.coroutines.flow.Flow

class FakeUserLocationDataSource(
    private val locationFlow: Flow<Result<Coordinates>>,
    private val startLocationSpyLambda: (Long) -> Unit = { },
) : UserLocationDataSource {
    override fun getLocationFlow(): Flow<Result<Coordinates>> = locationFlow

    override suspend fun startLocationUpdate(intervalMillis: Long) = startLocationSpyLambda(intervalMillis)
}
