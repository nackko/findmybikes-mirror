/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.location.domain.usecase.AutoSelectTripOriginStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationStationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripDestinationUseCase
import city.ludos.findmybikes.core.location.domain.usecase.SetTripOriginStationUseCase

class ClearTripUseCase(
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val autoSelectTripOriginStationUseCase: AutoSelectTripOriginStationUseCase,
) {
    suspend operator fun invoke() {
        setTripDestinationUseCase(
            destination = null,
        )
        setTripDestinationStationUseCase(
            destinationStationStep = null,
        )
        setTripOriginStationUseCase(
            originStationStep = null,
        )
        autoSelectTripOriginStationUseCase()
    }
}
