/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data

import city.ludos.findmybikes.core.mobility.domain.usecase.LocationUpdateStarterInterface

class FakeLocationUpdateStarter(
    private val spyLambda: (Long) -> Unit = { },
) : LocationUpdateStarterInterface {
    override suspend fun startLocationUpdate(intervalMillis: Long) {
        spyLambda(intervalMillis)
    }
}
