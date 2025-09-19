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
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class SetOptimalTripUseCase(
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
    private val getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
    private val scope: CoroutineScope,
) {
    suspend operator fun invoke() =
        withContext(scope.coroutineContext) {
            val trips =
                get20BestTripListUseCaseFlow()
                    .first { it.isNotEmpty() }

            // Prefer a trip whose 2nd leg is Defined and both ends are not CRITICAL.
            // If none match, fall back to the first trip with a Defined second leg.
            // If even that doesn't exist, do nothing (no-op)
            val bestTrip =
                trips.firstOrNull { trip ->
                    val secondLeg = trip.secondLeg as? TripLeg.Defined ?: return@firstOrNull false
                    val secondLegDepartAvailability =
                        getStationStatusByIdFlowUseCase(
                            stationId = (secondLeg.depart as? TripStep.OriginStationStep)?.id.orEmpty(),
                        ).first()
                            ?.availability
                            ?.freeBikeCount
                            ?.toAvailabilityLevel() ?: CRITICAL

                    val secondLegArrivalAvailability =
                        getStationStatusByIdFlowUseCase(
                            stationId = (secondLeg.arrival as? TripStep.DestinationStationStep)?.id.orEmpty(),
                        ).first()
                            ?.availability
                            ?.emptySlotCount
                            ?.toAvailabilityLevel() ?: CRITICAL

                    secondLegDepartAvailability != CRITICAL && secondLegArrivalAvailability != CRITICAL
                } ?: trips.firstOrNull { it.secondLeg is TripLeg.Defined } ?: return@withContext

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
