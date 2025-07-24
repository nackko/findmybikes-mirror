/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.TripOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface LocationRepositoryInterface {
    fun getUserLocationUpdatesFlow(): Flow<Result<Coordinates>>

    val tripOriginFlow: StateFlow<TripOrigin?>

    fun setTripOrigin(tripOrigin: TripOrigin?)
}
