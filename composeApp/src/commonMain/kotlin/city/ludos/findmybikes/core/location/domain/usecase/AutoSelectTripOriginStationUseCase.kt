/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull

class AutoSelectTripOriginStationUseCase(
    private val getUserLocationFlowUseCase: GetUserOriginFlowUseCase,
    private val getCurrentMobilityNetworkStationListFlowUseCase: GetCurrentMobilityNetworkStationListFlowUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
) {
    suspend operator fun invoke() {
        val userOrigin =
            getUserLocationFlowUseCase()
                .mapNotNull { tripOriginStep -> tripOriginStep.getOrNull() }
                .first()

        val stationList =
            getCurrentMobilityNetworkStationListFlowUseCase()
                .first { stationList -> stationList.isNotEmpty() }

        tryAutoSelectStation(
            stationList = stationList,
            userLocation = userOrigin.coordinates,
        )
    }

    private fun tryAutoSelectStation(
        stationList: List<Station>,
        userLocation: Coordinates,
    ) {
        val nearest = findNearestAvailableStation(stationList, userLocation) ?: return
        setTripOriginStationUseCase(originStationStep = nearest)
    }

    private fun findNearestAvailableStation(
        stationList: List<Station>,
        userLocation: Coordinates,
    ): TripStep.OriginStationStep? =
        stationList
            .asSequence()
            .filter { station -> station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL }
            .minByOrNull { station -> station.coordinates.distanceTo(destination = userLocation).meters }
            ?.toTripOriginStation()

    private fun Station.toTripOriginStation(): TripStep.OriginStationStep =
        TripStep.OriginStationStep(
            id = this.id,
            coordinates = this.coordinates,
            name = this.name,
        )
}
