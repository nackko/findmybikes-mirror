/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadString
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.core.mobility.domain.usecase.GetMobilityNetworkStatusFlowUseCase
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL

class SetOptimalTripUseCase(
    private val getSearchResultFlowUseCase: GetSearchResultFlowUseCase,
    private val getMobilityNetworkStatusFlowUseCase: GetMobilityNetworkStatusFlowUseCase,
    private val setTripOriginStationUseCase: SetTripOriginStationUseCase,
    private val setTripDestinationStationUseCase: SetTripDestinationStationUseCase,
    private val setTripDestinationUseCase: SetTripDestinationUseCase,
) {
    operator fun invoke(
        searchResultId: String,
        originUser: TripStep.OriginUser,
    ) {
        getSearchResultFlowUseCase()
            .value
            .getOrNull()
            ?.find { searchResult ->
                searchResult.id == searchResultId
            }?.let { searchResult ->

                val userCoordinates = originUser.coordinates
                val destinationCoordinates = searchResult.coordinates

                val directWalkDuration =
                    userCoordinates.durationTo(
                        to = destinationCoordinates,
                        by = VehicleType.Legs,
                    )

                val lowOrHighAvailabilityOriginStationList =
                    getMobilityNetworkStatusFlowUseCase()
                        .value
                        .map { mobilityNetworkStatus ->
                            mobilityNetworkStatus.stationList.filter { station ->
                                station.availability.freeBikeCount.toAvailabilityLevel() != CRITICAL
                            }
                        }.getOrElse { emptyList() }

                val lowOrHighAvailabilityDestinationStationList =
                    getMobilityNetworkStatusFlowUseCase()
                        .value
                        .map { mobilityNetworkStatus ->
                            mobilityNetworkStatus.stationList.filter { station ->
                                station.availability.emptySlotCount.toAvailabilityLevel() != CRITICAL
                            }
                        }.getOrElse { emptyList() }

                val nearestToOrigin =
                    lowOrHighAvailabilityOriginStationList
                        .sortedBy { station -> userCoordinates.distanceTo(destination = station.coordinates).meters }
                        .take(n = CANDIDATE_STATION_COUNT)

                val nearestToDestination =
                    lowOrHighAvailabilityDestinationStationList
                        .sortedBy { station -> destinationCoordinates.distanceTo(destination = station.coordinates).meters }
                        .take(n = CANDIDATE_STATION_COUNT)

                nearestToOrigin
                    .flatMap { originStation ->
                        nearestToDestination
                            .filter { destinationStation -> destinationStation != originStation }
                            .map { destinationStation -> originStation to destinationStation }
                    }.minByOrNull { (originStation, destinationStation) ->
                        userCoordinates.durationTo(to = originStation.coordinates, by = VehicleType.Legs) +
                            originStation.coordinates.durationTo(
                                to = destinationStation.coordinates,
                                by = VehicleType.Bike,
                            ) +
                            destinationStation.coordinates.durationTo(
                                to = destinationCoordinates,
                                by = VehicleType.Legs,
                            )
                    }?.let { (originStation, destinationStation) ->
                        val totalDuration =
                            userCoordinates.durationTo(to = originStation.coordinates, by = VehicleType.Legs) +
                                originStation.coordinates.durationTo(
                                    to = destinationStation.coordinates,
                                    by = VehicleType.Bike,
                                ) +
                                destinationStation.coordinates.durationTo(
                                    to = destinationCoordinates,
                                    by = VehicleType.Legs,
                                )

                        if (totalDuration < directWalkDuration) {
                            setTripOriginStationUseCase(
                                originStation =
                                    TripStep.OriginStation(
                                        coordinates = originStation.coordinates,
                                        id = originStation.id,
                                        name = originStation.name,
                                        vehicleCount = originStation.availability.freeBikeCount,
                                    ),
                            )
                            setTripDestinationStationUseCase(
                                destinationStation =
                                    TripStep.DestinationStation(
                                        coordinates = destinationStation.coordinates,
                                        id = destinationStation.id,
                                        name = destinationStation.name,
                                        slotCount = destinationStation.availability.emptySlotCount,
                                    ),
                            )
                        }
                        setTripDestinationUseCase(
                            destination =
                                TripStep.Destination(
                                    coordinates = destinationCoordinates,
                                    name = searchResult.name,
                                    address = searchResult.address.toHouseNumberAndRoadString(),
                                ),
                        )
                    }
            }
    }
}

private const val CANDIDATE_STATION_COUNT = 20
