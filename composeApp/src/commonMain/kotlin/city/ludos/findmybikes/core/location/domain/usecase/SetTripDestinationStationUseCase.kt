/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep

class SetTripDestinationStationUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(destinationStationStep: TripStep.DestinationStationStep?): Unit =
        repository.setTripDestinationStation(destinationStationStep = destinationStationStep)
}
