/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Defined
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Undefined
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Legs
import city.ludos.findmybikes.core.mobility.domain.usecase.GetStationStatusByIdFlowUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class GetOptimalTripUseCase(
    private val get20BestTripListUseCaseFlow: Get20BestTripListUseCaseFlow,
    private val getStationStatusByIdFlowUseCase: GetStationStatusByIdFlowUseCase,
) {
    operator fun invoke(): Flow<Trip?> =
        get20BestTripListUseCaseFlow()
            .flatMapLatest { trips ->
                when {
                    trips.isEmpty() -> flowOf(null)
                    else -> monitorStationsAndSelectBestTrip(trips)
                }
            }

    private fun monitorStationsAndSelectBestTrip(trips: List<Trip>): Flow<Trip> {
        val stationFlows = mutableMapOf<String, Flow<Pair<String, Boolean>>>()

        trips.forEach { trip ->
            val secondLeg = trip.secondLeg as? Defined
            val departStationId = (secondLeg?.depart as? TripStep.OriginStationStep)?.id
            val arrivalStationId = (secondLeg?.arrival as? TripStep.DestinationStationStep)?.id

            if (departStationId != null && !stationFlows.containsKey(departStationId)) {
                stationFlows[departStationId] = createOriginStationFlow(departStationId)
            }

            if (arrivalStationId != null && !stationFlows.containsKey(arrivalStationId)) {
                stationFlows[arrivalStationId] = createDestinationStationFlow(arrivalStationId)
            }
        }

        return combine(stationFlows.values.toList()) { stationStatuses ->
            val availabilityMap = stationStatuses.toMap()
            selectOptimalTrip(tripList = trips, stationAvailability = availabilityMap)
        }
    }

    private fun createOriginStationFlow(stationId: String): Flow<Pair<String, Boolean>> =
        getStationStatusByIdFlowUseCase(stationId)
            .map { status ->
                val availability =
                    status
                        ?.availability
                        ?.freeBikeCount
                        ?.toAvailabilityLevel() ?: CRITICAL
                val isOk = availability != CRITICAL
                stationId to isOk
            }

    private fun createDestinationStationFlow(stationId: String): Flow<Pair<String, Boolean>> =
        getStationStatusByIdFlowUseCase(stationId)
            .map { status ->
                val availability =
                    status
                        ?.availability
                        ?.emptySlotCount
                        ?.toAvailabilityLevel() ?: CRITICAL
                val isOk = availability != CRITICAL
                stationId to isOk
            }

    private fun selectOptimalTrip(
        tripList: List<Trip>,
        stationAvailability: Map<String, Boolean>,
    ): Trip {
        val bestTrip =
            tripList.firstOrNull { trip ->
                val secondLeg = trip.secondLeg as? Defined
                val departStationId = (secondLeg?.depart as? TripStep.OriginStationStep)?.id
                val arrivalStationId = (secondLeg?.arrival as? TripStep.DestinationStationStep)?.id

                val departOk = stationAvailability[departStationId] ?: false
                val arrivalOk = stationAvailability[arrivalStationId] ?: false

                departOk && arrivalOk
            } ?: tripList.firstOrNull()

        return evaluateTripAgainstWalking(bestTrip ?: Trip())
    }

    private fun evaluateTripAgainstWalking(trip: Trip): Trip {
        val firstLeg = trip.firstLeg as? Defined
        val thirdLeg = trip.thirdLeg as? Defined

        return if (firstLeg != null && thirdLeg != null) {
            val directWalkDuration =
                firstLeg.depart.coordinates.durationTo(
                    to = thirdLeg.arrival.coordinates,
                    by = Legs,
                )

            if (trip.totalDuration < directWalkDuration) {
                trip
            } else {
                trip.toWalkTrip()
            }
        } else {
            trip.toWalkTrip()
        }
    }

    private fun Trip.toWalkTrip(): Trip =
        when {
            firstLeg is Defined &&
                secondLeg is Undefined &&
                thirdLeg is Undefined -> {
                this
            }

            firstLeg is Defined &&
                secondLeg is Defined &&
                thirdLeg is Undefined -> {
                Trip(
                    firstLeg =
                        Defined(
                            depart = firstLeg.depart,
                            arrival = secondLeg.arrival,
                            mode = Legs,
                        ),
                )
            }

            firstLeg is Defined &&
                secondLeg is Defined &&
                thirdLeg is Defined -> {
                Trip(
                    firstLeg =
                        Defined(
                            depart = firstLeg.depart,
                            arrival = thirdLeg.arrival,
                            mode = Legs,
                        ),
                )
            }
            else -> this
        }
}
