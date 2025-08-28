/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged

class IsCityBikEsRequestInFlightUseCase(
    private val appStateRepository: AppStateRepositoryInterface,
) {
    operator fun invoke(): Flow<Boolean> = appStateRepository.isCityBikEsRequestInFlight.distinctUntilChanged()
}
