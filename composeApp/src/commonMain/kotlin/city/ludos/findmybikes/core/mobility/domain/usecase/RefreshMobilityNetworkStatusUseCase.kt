/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.appstate.repository.AppStateRepositoryInterface
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource.REMOTE
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext

class RefreshMobilityNetworkStatusUseCase(
    private val mobilityRepository: MobilityRepositoryInterface,
    private val appStateRepository: AppStateRepositoryInterface,
    private val scope: CoroutineScope,
) {
    suspend operator fun invoke(allowLocalData: Boolean) =
        withContext(scope.coroutineContext) {
            mobilityRepository
                .refreshCurrentMobilityNetworkStationList(
                    allowLocalData = allowLocalData,
                ).onSuccess { dataOrigin ->
                    if (dataOrigin == REMOTE) {
                        appStateRepository.setMobilityNetworkStationListLastUpdatedAsNow()
                    }
                }
        }
}
