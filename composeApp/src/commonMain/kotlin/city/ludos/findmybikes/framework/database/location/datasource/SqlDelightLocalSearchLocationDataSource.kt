/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 29, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.location.datasource

import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.core.data.database.Station
import city.ludos.findmybikes.core.location.data.datasource.LocalSearchLocationDataSourceInterface
import city.ludos.findmybikes.core.location.data.datasource.escapeForSearch
import city.ludos.findmybikes.core.location.data.datasource.foldForSearch
import city.ludos.findmybikes.core.mobility.data.toDomain

class SqlDelightLocalSearchLocationDataSource(
    private val database: FindmybikesDatabase,
    private val stationMapper: (Station) -> city.ludos.findmybikes.core.mobility.domain.entity.Station =
        { station -> station.toDomain() },
) : LocalSearchLocationDataSourceInterface {
    override suspend fun searchStationByNameContains(
        networkId: String,
        query: String,
    ): List<city.ludos.findmybikes.core.mobility.domain.entity.Station> {
        val foldedQuery = escapeForSearch(query = foldForSearch(toFold = query))
        return database.stationsQueries
            .selectStationsByNameContains(
                network_id = networkId,
                value_ = foldedQuery,
            ).executeAsList()
            .map(transform = stationMapper)
    }
}
