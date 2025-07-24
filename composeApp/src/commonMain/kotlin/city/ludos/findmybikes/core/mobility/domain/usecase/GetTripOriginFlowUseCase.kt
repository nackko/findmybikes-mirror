/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.entity.TripOrigin
import kotlinx.coroutines.flow.StateFlow

class GetTripOriginFlowUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(): StateFlow<TripOrigin?> = repository.tripOriginFlow
}
