/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.core.appstate.data.datasource

import kotlinx.coroutines.flow.Flow

interface AppStateDataSource {
    suspend fun getMobilityNetworkListLastUpdated(): Long?

    suspend fun setMobilityNetworkListLastUpdated(mobilityNetworkListLastUpdated: Long)

    fun getMobilityNetworkStationListLastUpdated(): Flow<Long?>

    suspend fun setMobilityNetworkStationListLastUpdated(mobilityNetworkStationListLastUpdated: Long)
}
