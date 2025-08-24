/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface

class RefreshMobilityNetworkStatusUseCase(
    private val repository: MobilityRepositoryInterface,
) {
    suspend operator fun invoke(
        allowLocalData: Boolean,
        mobilityNetworkId: String?,
    ) = repository.refreshMobilityNetworkStationList(
        allowLocalData = allowLocalData,
        mobilityNetworkId = mobilityNetworkId,
    )
}
