/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

class SetOptimalTripUseCase(
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
) {
    suspend operator fun invoke() {
        val bestTrip =
            get20BestTripListUseCaseFlow()
                .filter { tripList -> tripList.isNotEmpty() }
                .first()
                .first { trip ->
                    val secondLeg = trip.secondLeg as TripLeg.Defined
                    (secondLeg.depart as TripStep.OriginStation).vehicleCount.toAvailabilityLevel() != CRITICAL &&
                        (secondLeg.arrival as TripStep.DestinationStation).slotCount.toAvailabilityLevel() != CRITICAL
                }

        val directWalkDuration =
            (bestTrip.firstLeg as TripLeg.Defined)
                .depart.coordinates
                .durationTo(
                    to = (bestTrip.thirdLeg as TripLeg.Defined).arrival.coordinates,
                    by = VehicleType.Legs,
                )

        val secondLeg = bestTrip.secondLeg as TripLeg.Defined

        if (bestTrip.totalDuration < directWalkDuration) {
            setTripOriginStationUseCase(
                originStation = secondLeg.depart as TripStep.OriginStation,
            )
            setTripDestinationStationUseCase(
                destinationStation = secondLeg.arrival as TripStep.DestinationStation,
            )
        }
    }
}
