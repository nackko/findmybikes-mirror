/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.takeWhile

class AutoSelectTripOriginStationUseCase(
    private val getUserLocationFlowUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
) {
    suspend operator fun invoke() {
        combine(
            getMobilityNetworkStatusFlowUseCase(),
            getTripOriginStationFlowUseCase(),
            getUserLocationFlowUseCase()
                .filterNotNull(),
        ) { networkStatus, tripOrigin, userLocationResult ->
            AutoSelectionData(
                networkStatus = networkStatus,
                currentTripOrigin = tripOrigin,
                userLocationResult = userLocationResult,
            )
        }.takeWhile { data -> data.currentTripOrigin == null }
            .collect { data ->
                tryAutoSelectStation(data = data)
            }
    }

    private fun tryAutoSelectStation(data: AutoSelectionData) {
        val nearestStation = findNearestAvailableStation(data) ?: return

        setTripOriginStationUseCase(originStation = nearestStation)
    }

    private fun findNearestAvailableStation(data: AutoSelectionData): TripStep.OriginStation? {
        val stationList = data.networkStatus.getOrNull()?.stationList
        val userLocation = data.userLocationResult.getOrNull()

        if (stationList.isNullOrEmpty() || userLocation == null) {
            return null
        }

        return stationList
            .filter { station ->
                station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL
            }.minByOrNull { station ->
                station.coordinates.distanceTo(userLocation.coordinates).meters
            }?.toTripOriginStation()
    }

    private fun Station.toTripOriginStation(): TripStep.OriginStation =
        TripStep.OriginStation(
            id = this.id,
            coordinates = this.coordinates,
            name = this.name,
            vehicleCount = this.availability.freeBikeCount,
        )

    private data class AutoSelectionData(
        val networkStatus: Result<MobilityNetworkStatus>,
        val currentTripOrigin: TripStep.OriginStation?,
        val userLocationResult: Result<TripStep.OriginUser>,
    )
}
