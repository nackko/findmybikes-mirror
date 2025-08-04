/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.repository

import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import kotlinx.coroutines.flow.StateFlow

interface MobilityRepositoryInterface {
    val statusFlow: StateFlow<Result<MobilityNetworkStatus>>

    suspend fun getStatus(mobilityNetworkId: String?)

    suspend fun getNetworkLocationList(): Result<List<MobilityNetworkDetails>>

    val currentMobilityNetworkDetailsFlow: StateFlow<MobilityNetworkDetails?>

    fun setCurrentMobilityNetworkDetails(mobilityNetworkDetails: MobilityNetworkDetails)
}
