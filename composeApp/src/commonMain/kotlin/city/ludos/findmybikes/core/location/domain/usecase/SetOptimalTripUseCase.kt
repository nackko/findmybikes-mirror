/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlinx.coroutines.flow.first

class SetOptimalTripUseCase(
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
) {
    suspend operator fun invoke() {
        val trips =
            get20BestTripListUseCaseFlow()
                .first { it.isNotEmpty() }

        // Prefer a trip whose 2nd leg is Defined and both ends are not CRITICAL.
        // If none match, fall back to the first trip with a Defined second leg.
        // If even that doesn't exist, do nothing (no-op)
        val bestTrip =
            trips.firstOrNull { trip ->
                val secondLeg = trip.secondLeg as? TripLeg.Defined ?: return@firstOrNull false
                val departOk =
                    (secondLeg.depart as? TripStep.OriginStationStep)
                        ?.vehicleCount
                        ?.toAvailabilityLevel() != CRITICAL
                val arrivalOk =
                    (secondLeg.arrival as? TripStep.DestinationStationStep)
                        ?.slotCount
                        ?.toAvailabilityLevel() != CRITICAL
                departOk && arrivalOk
            } ?: trips.firstOrNull { it.secondLeg is TripLeg.Defined } ?: return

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
                originStationStep = secondLeg.depart as TripStep.OriginStationStep,
            )
            setTripDestinationStationUseCase(
                destinationStationStep = secondLeg.arrival as TripStep.DestinationStationStep,
            )
        }
    }
}
