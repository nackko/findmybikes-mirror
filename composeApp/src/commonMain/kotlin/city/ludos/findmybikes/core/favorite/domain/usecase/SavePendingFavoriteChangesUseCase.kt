/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 14, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkDetailsFlowUseCase
import kotlinx.coroutines.flow.first

class SavePendingFavoriteChangesUseCase(
    private val repository: FavoriteRepositoryInterface,
    private val getFavoriteListFlowUseCase: GetFavoriteListFlowUseCase,
    private val getPendingFavoriteChangesUseCase: GetPendingFavoriteChangesUseCase,
    private val getCurrentMobilityNetworkDetailsFlowUseCase: GetCurrentMobilityNetworkDetailsFlowUseCase,
) {
    suspend operator fun invoke() {
        getCurrentMobilityNetworkDetailsFlowUseCase().value?.id?.let { mobilityNetworkId ->
            val currentFavoriteList = getFavoriteListFlowUseCase(mobilityNetworkId).first()
            val pendingFavoriteList = getPendingFavoriteChangesUseCase().first() ?: emptyList()

            val currentFavoriteMap = currentFavoriteList.associateBy { it.id }
            val updatedFavoriteMap = pendingFavoriteList.associateBy { it.id }

            val favoriteToDeleteList =
                currentFavoriteList.filter { current ->
                    !updatedFavoriteMap.containsKey(current.id)
                }

            val favoriteToUpdateList =
                pendingFavoriteList.filter { favorite ->
                    val current = currentFavoriteMap[favorite.id]
                    current != null &&
                        (
                            current.displayName != favorite.displayName ||
                                current.uiIndex != favorite.uiIndex
                        )
                }

            favoriteToDeleteList.forEach { favoriteToDelete ->
                repository.deleteFavorite(favoriteId = favoriteToDelete.id)
            }

            favoriteToUpdateList.forEach { updatedFavorite ->
                val currentFavorite = currentFavoriteMap[updatedFavorite.id]

                if (currentFavorite?.displayName != updatedFavorite.displayName) {
                    repository.updateFavoriteDisplayName(
                        displayName = updatedFavorite.displayName,
                        favoriteId = updatedFavorite.id,
                    )
                }

                if (currentFavorite?.uiIndex != updatedFavorite.uiIndex) {
                    repository.updateFavoriteUiIndex(
                        uiIndex = updatedFavorite.uiIndex,
                        favoriteId = updatedFavorite.id,
                    )
                }
            }
        }
    }
}
