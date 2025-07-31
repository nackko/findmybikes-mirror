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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.takeWhile

class AutoSelectTripOriginStationUseCase(
    private val getUserLocationFlowUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getTripOriginStationFlowUseCase: GetTripOriginStationFlowUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
) {
    operator fun invoke(scope: CoroutineScope) {
        combine(
            getMobilityNetworkStatusFlowUseCase(),
            getTripOriginStationFlowUseCase(),
            getUserLocationFlowUseCase(),
        ) { networkStatus, tripOrigin, userLocationResult ->
            Triple(first = networkStatus, second = tripOrigin, third = userLocationResult)
        }.takeWhile { (_, tripOrigin, _) -> tripOrigin == null }
            .mapNotNull { (networkStatus, _, userLocationResult) ->
                val stationList = networkStatus.getOrNull()?.stationList
                val userLocation = userLocationResult.getOrNull()

                if (stationList != null && userLocation != null && stationList.isNotEmpty()) {
                    stationList to userLocation
                } else {
                    null
                }
            }.map { (stationList, originUser) ->
                stationList
                    .filter { station -> station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL }
                    .minByOrNull { station -> station.coordinates.distanceTo(destination = originUser.coordinates).meters }
                    ?.let { tripOriginStation ->
                        setTripOriginStationUseCase(
                            originStation =
                                TripStep.OriginStation(
                                    id = tripOriginStation.id,
                                    coordinates = tripOriginStation.coordinates,
                                    name = tripOriginStation.name,
                                    vehicleCount = tripOriginStation.availability.freeBikeCount,
                                ),
                        )
                    }
            }.launchIn(scope)
    }
}
