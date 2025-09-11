/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 10, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.entity.DestinationSheetVisibility
import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface

class UpdateDestinationSheetVisibilityUseCase(
    private val repository: AppStateRepositoryInterface,
) {
    operator fun invoke(visibility: DestinationSheetVisibility) = repository.setDestinationSheetVisibility(visibility = visibility)
}
