/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on October 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.entity.Dependency
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface

class GetDependencyListUseCase(
    private val appStateRepository: AppStateRepositoryInterface,
) {
    suspend operator fun invoke(): List<Dependency> = appStateRepository.getDependencyList()
}
