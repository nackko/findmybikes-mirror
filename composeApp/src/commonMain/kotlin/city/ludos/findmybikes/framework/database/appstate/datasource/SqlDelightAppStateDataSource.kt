/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.appstate.datasource

import city.ludos.findmybikes.core.appstate.data.datasource.AppStateDataSource
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase

class SqlDelightAppStateDataSource(
    private val database: FindmybikesDatabase,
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

    override suspend fun getMobilityNetworkStationListLastUpdated(): Long? =
        database.appStateQueries
            .selectStationsLastUpdated()
            .executeAsOneOrNull()
            ?.stations_last_updated

    override suspend fun setMobilityNetworkStationListLastUpdated(mobilityNetworkStationListLastUpdated: Long) {
        database.appStateQueries
            .upsertStationsLastUpdated(
                stations_last_updated = mobilityNetworkStationListLastUpdated,
            )
    }
}
