/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import kotlinx.coroutines.flow.Flow

interface UserLocationDataSource {
    fun getLocationFlow(): Flow<Result<Coordinates>>

    suspend fun startLocationUpdate(intervalMillis: Long)
}
