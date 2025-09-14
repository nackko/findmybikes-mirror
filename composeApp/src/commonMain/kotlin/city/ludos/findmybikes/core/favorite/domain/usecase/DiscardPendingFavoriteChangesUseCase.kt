/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface

class DiscardPendingFavoriteChangesUseCase(
    private val repository: AppStateRepositoryInterface,
) {
    suspend operator fun invoke() = repository.discardPendingFavoriteChanges()
}
