/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import kotlinx.coroutines.flow.Flow

@KoverExclude
class GetOriginStationFilterActiveFlowUseCase(
    private val repository: AppStateRepositoryInterface,
) {
    operator fun invoke(): Flow<Boolean> = repository.isOriginStationFilterActive
}
