/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.appstate.datasource

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SqlDelightAppStateDataSource(
    private val database: FindmybikesDatabase,
    private val scope: CoroutineScope,
) : AppStateDataSource {
    override suspend fun getMobilityNetworkListLastUpdated(): Long? =
        database.appStateQueries
            .selectMobilityNetworksLastUpdated()
            .executeAsOneOrNull()
            ?.mobility_networks_last_updated

    override suspend fun setMobilityNetworkListLastUpdated(mobilityNetworkListLastUpdated: Long) {
        database.appStateQueries
            .upsertMobilityNetworksLastUpdated(mobility_networks_last_updated = mobilityNetworkListLastUpdated)
    }

    override fun getMobilityNetworkStationListLastUpdated(): Flow<Long?> =
        database.appStateQueries
            .selectStationsLastUpdated()
            .asFlow()
            .mapToOneOrNull(scope.coroutineContext)
            .map { queryResult ->
                queryResult?.stations_last_updated
            }

    override suspend fun setMobilityNetworkStationListLastUpdated(mobilityNetworkStationListLastUpdated: Long) {
        database.appStateQueries
            .upsertStationsLastUpdated(
                stations_last_updated = mobilityNetworkStationListLastUpdated,
            )
    }
}
