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

class RefreshMobilityNetworkStatusUseCase(
    private val mobilityRepository: MobilityRepositoryInterface,
    private val appStateRepository: AppStateRepositoryInterface,
) {
    suspend operator fun invoke(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ) = mobilityRepository
        .refreshMobilityNetworkStationList(
            allowLocalData = allowLocalData,
            mobilityNetworkId = mobilityNetworkId,
        ).onSuccess { dataOrigin ->
            if (dataOrigin == REMOTE) {
                appStateRepository.setMobilityNetworkStationListLastUpdatedAsNow()
            }
        }
}
