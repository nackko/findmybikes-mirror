/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 13, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.feature.destinationsheet.ui.component.FavoriteId
import kotlinx.coroutines.flow.Flow

class GetEditingFavoriteIdUseCase(
    private val repository: AppStateRepositoryInterface,
) {
    operator fun invoke(): Flow<FavoriteId?> = repository.editingFavoriteId
}
