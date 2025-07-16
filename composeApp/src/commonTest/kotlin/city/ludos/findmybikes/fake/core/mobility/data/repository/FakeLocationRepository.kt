/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.common.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.repository.LocationRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

/**
 * Fake LocationRepository that returns an empty flow
 */
internal class FakeEmptyLocationRepository : LocationRepositoryInterface {
    override fun getLocationFlow(): Flow<Result<Coordinates>> = emptyFlow()
}

/**
 * Fake LocationRepository that returns a successful coordinate result
 */
internal class FakeSuccessLocationRepository(
    private val coordinates: Coordinates = Coordinates(latitude = 45.53543, longitude = -73.5822),
) : LocationRepositoryInterface {
    override fun getLocationFlow(): Flow<Result<Coordinates>> = flowOf(Result.success(coordinates))
}

/**
 * Fake LocationRepository that returns a failure result
 */
internal class FakeFailureLocationRepository(
    private val exception: Exception,
) : LocationRepositoryInterface {
    override fun getLocationFlow(): Flow<Result<Coordinates>> = flowOf(Result.failure(exception))
}
