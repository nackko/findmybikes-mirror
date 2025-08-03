/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class Get20BestTripListUseCaseFlow(
    private val getUserOriginFlowUseCase: GetUserOriginFlowUseCase,
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val scope: CoroutineScope,
) {
    operator fun invoke(): StateFlow<List<Trip>> = best20TripListFlow

    private val best20TripListFlow by lazy {
        combine(
            getTripDestinationUseCase(),
            getUserOriginFlowUseCase().filterNotNull().distinctUntilChanged(),
            getMobilityNetworkStatusFlowUseCase(),
        ) { destination, originUser, mobilityStatusResponse ->
            Triple(destination, originUser.getOrNull(), mobilityStatusResponse.getOrNull())
        }.mapLatest { (destination, originUser, mobilityStatus) ->
            if (destination == null || mobilityStatus == null || originUser == null) {
                return@mapLatest emptyList()
            }

            val userCoordinates = originUser.coordinates
            val destinationCoordinates = destination.coordinates
            val stationList = mobilityStatus.stationList

            val nearestToUser =
                stationList.takeNearestUntilPreferredCount(
                    fromCoordinates = userCoordinates,
                    isPreferred = { station -> station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL },
                )

            val nearestToDestination =
                stationList.takeNearestUntilPreferredCount(
                    fromCoordinates = destinationCoordinates,
                    isPreferred = { station -> station.availability.emptySlotCount.toAvailabilityLevel() != CRITICAL },
                )

            val tripOptions = mutableListOf<Trip>()

            for (originStation in nearestToUser) {
                for (destinationStation in nearestToDestination) {
                    if (originStation == destinationStation) {
                        continue
                    }

                    val walkToOriginStationDuration =
                        userCoordinates.durationTo(
                            to = originStation.coordinates,
                            by = VehicleType.Legs,
                        )
                    val bikeToDestinationStationDuration =
                        originStation.coordinates.durationTo(
                            to = destinationStation.coordinates,
                            by = VehicleType.Bike,
                        )
                    val walkToDestinationDuration =
                        destinationStation.coordinates.durationTo(
                            to = destinationCoordinates,
                            by = VehicleType.Legs,
                        )
                    val totalDurationMinutes =
                        walkToOriginStationDuration +
                            bikeToDestinationStationDuration +
                            walkToDestinationDuration

                    val originStationStep =
                        TripStep.OriginStation(
                            coordinates = originStation.coordinates,
                            id = originStation.id,
                            name = originStation.name,
                            vehicleCount = originStation.availability.freeBikeCount,
                        )
                    val destinationStationStep =
                        TripStep.DestinationStation(
                            coordinates = destinationStation.coordinates,
                            id = destinationStation.id,
                            name = destinationStation.name,
                            slotCount = destinationStation.availability.emptySlotCount,
                        )
                    val destinationStep =
                        TripStep.Destination(
                            coordinates = destinationCoordinates,
                            name = destination.name,
                            address = destination.address,
                        )

                    val firstLeg =
                        TripLeg.Defined(
                            depart = originUser,
                            arrival = originStationStep,
                            duration = walkToOriginStationDuration,
                        )
                    val secondLeg =
                        TripLeg.Defined(
                            depart = originStationStep,
                            arrival = destinationStationStep,
                            duration = bikeToDestinationStationDuration,
                        )
                    val thirdLeg =
                        TripLeg.Defined(
                            depart = destinationStationStep,
                            arrival = destinationStep,
                            duration = walkToDestinationDuration,
                        )

                    tripOptions +=
                        Trip(
                            firstLeg = firstLeg,
                            secondLeg = secondLeg,
                            thirdLeg = thirdLeg,
                            totalDuration = totalDurationMinutes,
                        )
                }
            }
            tripOptions
                .sortedBy { trip -> trip.totalDuration }
                .take(n = TRIP_COUNT)
        }.distinctUntilChanged()
            .stateIn(
                scope = scope,
                started = Eagerly,
                initialValue = emptyList(),
            )
    }

    private fun List<Station>.takeNearestUntilPreferredCount(
        fromCoordinates: Coordinates,
        isPreferred: (Station) -> Boolean,
    ): List<Station> =
        buildList {
            val sorted = this@takeNearestUntilPreferredCount.sortedBy { fromCoordinates.distanceTo(destination = it.coordinates).meters }
            var preferredSeen = 0
            for (station in sorted) {
                add(station)
                if (isPreferred(station) && ++preferredSeen >= PREFERRED_STATION_COUNT) break
            }
        }
}

private const val PREFERRED_STATION_COUNT = 20
private const val TRIP_COUNT = 25
