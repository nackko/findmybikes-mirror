/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 15, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.repository.LocationRepositoryInterface
import kotlinx.coroutines.flow.SharedFlow

class GetLocationFlowUseCase(
    private val repository: LocationRepositoryInterface,
) {
    operator fun invoke(): SharedFlow<Result<Coordinates>> = repository.userLocationFlow
}
