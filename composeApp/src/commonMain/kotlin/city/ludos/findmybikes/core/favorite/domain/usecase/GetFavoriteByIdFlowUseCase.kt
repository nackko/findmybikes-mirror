/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 28, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import kotlinx.coroutines.flow.Flow

class GetFavoriteByIdFlowUseCase(
    private val repository: FavoriteRepositoryInterface,
) {
    operator fun invoke(favoriteId: String): Flow<Favorite?> = repository.getFavoriteById(favoriteId = favoriteId)
}
