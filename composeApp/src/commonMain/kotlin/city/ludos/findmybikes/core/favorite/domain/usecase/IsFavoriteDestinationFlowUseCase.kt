/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.favorite.domain.usecase

import city.ludos.findmybikes.core.domain.favorite.repository.FavoriteRepositoryInterface
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import kotlinx.coroutines.flow.Flow

class IsFavoriteDestinationFlowUseCase(
    private val repository: FavoriteRepositoryInterface,
) {
    operator fun invoke(
        mobilityNetworkId: String,
        destination: TripStep.Destination,
    ): Flow<Boolean> =
        repository.isFavoriteDestination(
            mobilityNetworkId = mobilityNetworkId,
            destination = destination,
        )
}
