/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.mobility.datasource

import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import city.ludos.findmybikes.core.data.database.Mobility_network
import city.ludos.findmybikes.core.data.database.Station
import city.ludos.findmybikes.core.location.data.datasource.foldForSearch
import city.ludos.findmybikes.core.mobility.data.datasource.LocalMobilityDataSource
import city.ludos.findmybikes.core.mobility.data.toDomain
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import kotlin.time.ExperimentalTime

class SqlDelightMobilityDataSource(
    private val database: FindmybikesDatabase,
    private val stationMapper: (Station) -> city.ludos.findmybikes.core.mobility.domain.entity.Station =
        { station -> station.toDomain() },
    private val mobilityNetworkMapper: (Mobility_network) -> MobilityNetworkDetails =
        { mobilityNetwork -> mobilityNetwork.toDomain() },
) : LocalMobilityDataSource {
    override suspend fun markAllStationsAsNotCurrentForNetwork(networkId: String) {
        database.stationsQueries.markAllAsNotCurrentForNetwork(network_id = networkId)
    }

    override suspend fun deleteUntouchedStationsForNetwork(networkId: String) {
        database.stationsQueries.deleteUntouchedForNetwork(network_id = networkId)
    }

    override suspend fun getStationListByMobilityNetwork(
        networkId: String,
    ): List<city.ludos.findmybikes.core.mobility.domain.entity.Station> =
        database.stationsQueries
            .selectStationsByNetwork(
                network_id = networkId,
            ).executeAsList()
            .map(transform = stationMapper)

    @OptIn(ExperimentalTime::class)
    override suspend fun upsertStationListForMobilityNetwork(
        networkId: String,
        stationList: List<city.ludos.findmybikes.core.mobility.domain.entity.Station>,
    ) {
        database.stationsQueries.transaction {
            stationList.forEach { station ->
                with(station) {
                    database.stationsQueries.upsertStation(
                        network_id = networkId,
                        station_id = id,
                        name = name,
                        name_folded = foldForSearch(toFold = name),
                        latitude = coordinates.latitude,
                        longitude = coordinates.longitude,
                        free_bike_count = availability.freeBikeCount.toLong(),
                        empty_slot_count = availability.emptySlotCount.toLong(),
                        total_slot_count = availability.totalSlotCount.toLong(),
                        available_ebike_count = availability.availableEbikeCount.toLong(),
                        last_updated_remote = lastUpdatedRemote.toEpochMilliseconds(),
                    )
                }
            }
        }
    }

    override suspend fun markAllMobilityNetworkAsNotCurrent() {
        database.mobilityNetworksQueries.markAllAsNotCurrent()
    }

    override suspend fun deleteUntouchedMobilityNetworks() {
        database.mobilityNetworksQueries.deleteUntouched()
    }

    override suspend fun getMobilityNetworkList(): List<MobilityNetworkDetails> =

        database.mobilityNetworksQueries
            .selectAll()
            .executeAsList()
            .map(transform = mobilityNetworkMapper)

    override suspend fun upsertMobilityNetworkList(networkList: List<MobilityNetworkDetails>) {
        database.mobilityNetworksQueries.transaction {
            networkList.forEach { network ->
                with(network) {
                    database.mobilityNetworksQueries.upsert(
                        id = id,
                        name = name,
                        city = city,
                        country = country,
                        latitude = location.latitude,
                        longitude = location.longitude,
                    )
                }
            }
        }
    }
}
