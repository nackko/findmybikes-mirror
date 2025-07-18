/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 17, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

class StartLocationUpdateUseCase(
    private val starter: LocationUpdateStarterInterface,
) {
    suspend operator fun invoke(intervalMillis: Long) = starter.startLocationUpdate(intervalMillis = intervalMillis)
}
