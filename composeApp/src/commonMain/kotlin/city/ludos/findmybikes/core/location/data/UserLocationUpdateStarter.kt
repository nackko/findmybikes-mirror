/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data

import city.ludos.findmybikes.core.location.data.datasource.UserLocationDataSource
import city.ludos.findmybikes.core.mobility.domain.usecase.LocationUpdateStarterInterface

class UserLocationUpdateStarter(
    private val dataSource: UserLocationDataSource,
) : LocationUpdateStarterInterface {
    override suspend fun startLocationUpdate(intervalMillis: Long) {
        dataSource.startLocationUpdate(intervalMillis = intervalMillis)
    }
}
