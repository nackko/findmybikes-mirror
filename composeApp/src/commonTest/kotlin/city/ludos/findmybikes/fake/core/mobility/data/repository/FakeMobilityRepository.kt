/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.repository

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.repository.DataSource
import city.ludos.findmybikes.core.mobility.domain.repository.MobilityRepositoryInterface
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

internal class FakeFailureMobilityRepository(
    private val exception: Throwable,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkIdFlow = MutableStateFlow<String?>(null)
    override val currentMobilityNetworkIdFlow: Flow<String?> = _currentMobilityNetworkIdFlow.asStateFlow()

    // Failure fake: always empty list
    override val currentMobilityNetworkStationListFlow: Flow<List<Station>> =
        _currentMobilityNetworkIdFlow.map { emptyList<Station>() }

    override fun getStationStatusById(stationId: String): Flow<Station?> = _currentMobilityNetworkIdFlow.map { null }

    private val _currentMobilityNetworkDetailsFlow = MutableStateFlow<MobilityNetworkDetails?>(null)
    override val currentMobilityNetworkDetailsFlow: Flow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
        _currentMobilityNetworkDetailsFlow.value = null // failure fake keeps details null
    }

    override suspend fun refreshCurrentMobilityNetworkStationList(allowLocalData: Boolean): Result<DataSource> = Result.failure(exception)

    override suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>> = Result.failure(exception)
}

internal class FakeSuccessMobilityRepository(
    private val stationList: List<Station>,
    private val networkList: List<MobilityNetworkDetails> = emptyList(),
    initialMobilityNetworkId: String? = null,
    private val refreshOrigin: DataSource = DataSource.REMOTE,
) : MobilityRepositoryInterface {
    private val _currentMobilityNetworkIdFlow = MutableStateFlow<String?>(initialMobilityNetworkId)
    override val currentMobilityNetworkIdFlow: Flow<String?> = _currentMobilityNetworkIdFlow.asStateFlow()

    /**
     * Details flow:
     * - If the selected id matches an entry in [networkList], emit that entry.
     * - Otherwise, emit a synthesized fallback with the same id so downstream
     *   collectors (that use filterNotNull) never stall.
     */
    private val _currentMobilityNetworkDetailsFlow =
        MutableStateFlow<MobilityNetworkDetails?>(
            initialMobilityNetworkId?.let { id ->
                networkList.firstOrNull { it.id == id } ?: synthesizeDetails(id)
            },
        )

    override val currentMobilityNetworkDetailsFlow: Flow<MobilityNetworkDetails?> =
        _currentMobilityNetworkDetailsFlow.asStateFlow()

    // Stations: emit provided list whenever an id is set; empty when no id.
    override val currentMobilityNetworkStationListFlow: Flow<List<Station>> =
        _currentMobilityNetworkIdFlow.map { id ->
            if (id == null) emptyList() else stationList
        }

    override fun getStationStatusById(stationId: String): Flow<Station?> =
        currentMobilityNetworkStationListFlow.map { list -> list.firstOrNull { it.id == stationId } }

    override fun setCurrentMobilityNetworkId(mobilityNetworkId: String) {
        _currentMobilityNetworkIdFlow.value = mobilityNetworkId
        _currentMobilityNetworkDetailsFlow.value =
            networkList.firstOrNull { it.id == mobilityNetworkId } ?: synthesizeDetails(mobilityNetworkId)
    }

    override suspend fun refreshCurrentMobilityNetworkStationList(allowLocalData: Boolean): Result<DataSource> {
        // Ensure an id exists so flows downstream won’t hang in tests that call refresh first.
        if (_currentMobilityNetworkIdFlow.value == null) {
            _currentMobilityNetworkIdFlow.value =
                networkList.firstOrNull()?.id ?: "fake-network-id"
            // Keep details consistent with the new id.
            val id = _currentMobilityNetworkIdFlow.value!!
            _currentMobilityNetworkDetailsFlow.value =
                networkList.firstOrNull { it.id == id } ?: synthesizeDetails(id)
        }
        return Result.success(refreshOrigin)
    }

    override suspend fun getMobilityNetworkList(allowLocalData: Boolean): Result<List<MobilityNetworkDetails>> = Result.success(networkList)

    // ---------- helpers (private, no signature changes) -----------------------------------------

    private fun synthesizeDetails(id: String) =
        MobilityNetworkDetails(
            id = id,
            name = id, // simple, stable fallback
            location = Coordinates(0.0, 0.0),
            city = "null",
            country = "null",
        )
}
