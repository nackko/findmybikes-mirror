/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.usecase

import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.Trip
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.data.toAvailabilityLevel
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Bike
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Legs
import city.ludos.findmybikes.core.mobility.domain.usecase.GetCurrentMobilityNetworkStationListFlowUseCase
import city.ludos.findmybikes.core.mobility.domain.usecase.GetUserOriginFlowUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Duration

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class Get20BestTripListUseCaseFlow(
    private val getUserOriginFlowUseCase: GetUserOriginFlowUseCase,
    private val getCurrentMobilityNetworkStationListFlowUseCase: GetCurrentMobilityNetworkStationListFlowUseCase,
    private val getTripDestinationUseCase: GetTripDestinationFlowUseCase,
    private val scope: CoroutineScope,
) {
    operator fun invoke(): StateFlow<List<Trip>> = bestTripListFlow

    private val bestTripListFlow by lazy {
        combine(
            getTripDestinationUseCase(),
            getUserOriginFlowUseCase()
                .mapNotNull { it.getOrNull() },
            getCurrentMobilityNetworkStationListFlowUseCase(),
        ) { destination, originUserResult, stationListResponse ->
            Triple(destination, originUserResult, stationListResponse.getOrNull())
        }.mapLatest { (destination, originUser, stationList) ->
            if (destination == null || stationList == null) {
                emptyList()
            } else {
                computeTrips(
                    originUser = originUser,
                    destination = destination,
                    stationList = stationList,
                )
            }
        }.distinctUntilChanged()
            .stateIn(
                scope = scope,
                started = Eagerly,
                initialValue = emptyList(),
            )
    }

    private fun computeTrips(
        originUser: TripStep.OriginUser,
        destination: TripStep.Destination,
        stationList: List<Station>,
    ): List<Trip> {
        val userCoordinates = originUser.coordinates
        val destinationCoordinates = destination.coordinates

        // Caches for expensive computation
        val distanceCache = mutableMapOf<DistanceKey, Double>()
        val durationCache = mutableMapOf<DurationKey, Duration>()

        fun distanceCached(
            from: Coordinates,
            to: Coordinates,
        ): Double {
            val key = DistanceKey(from, to)
            return distanceCache.getOrPut(key) {
                from.distanceTo(destination = to).meters
            }
        }

        fun durationCached(
            from: Coordinates,
            to: Coordinates,
            by: VehicleType,
        ): Duration {
            val key = DurationKey(from, to, by)
            return durationCache.getOrPut(key) {
                from.durationTo(to = to, by = by)
            }
        }

        // Base sorted lists for widening
        val originsByProximityToUser = stationList.sortedBy { distanceCached(userCoordinates, it.coordinates) }
        val destinationsByProximityToDestination = stationList.sortedBy { distanceCached(destinationCoordinates, it.coordinates) }

        // Collector result holder
        data class CollectedTrips(
            val highAvailability: List<Trip>,
            val skippedLowAvailability: List<Trip>,
        )

        // Generic collector: primary = origin/destination side, secondary = the other
        fun collectBestPerPrimary(
            primaryStations: List<Station>,
            secondaryStations: List<Station>,
            isPrimaryHigh: (Station) -> Boolean,
            secondaryFilter: (primary: Station, secondary: Station) -> Boolean,
            buildTrip: (primary: Station, secondary: Station) -> Trip?,
            quota: Int,
        ): CollectedTrips {
            val bestPerPrimary = mutableMapOf<String, Trip>() // primaryId -> best trip so far
            val highAvail = mutableListOf<Trip>()
            val skippedLow = mutableListOf<Trip>()

            var primaryWindow = INITIAL_WINDOW_SIZE.coerceAtMost(primaryStations.size)
            var secondaryWindow = INITIAL_WINDOW_SIZE.coerceAtMost(secondaryStations.size)

            fun recomputeBuckets() {
                val primaries = primaryStations.take(primaryWindow)
                val secondaries = secondaryStations.take(secondaryWindow)

                // Update best per primary
                primaries.forEach { primary ->
                    val candidateBest =
                        secondaries
                            .asSequence()
                            .filter { secondaryFilter(primary, it) }
                            .mapNotNull { secondary -> buildTrip(primary, secondary) }
                            .minByOrNull { it.totalDuration }

                    if (candidateBest != null) {
                        val existing = bestPerPrimary[primary.id]
                        if (existing == null || candidateBest.totalDuration < existing.totalDuration) {
                            bestPerPrimary[primary.id] = candidateBest
                        }
                    }
                }

                // Rebuild quotas in full primary order
                highAvail.clear()
                skippedLow.clear()
                for (primary in primaryStations) {
                    val trip = bestPerPrimary[primary.id] ?: continue
                    if (isPrimaryHigh(primary)) {
                        if (highAvail.size < quota) highAvail += trip
                    } else {
                        if (highAvail.size < quota) skippedLow += trip
                    }
                    if (highAvail.size >= quota) break
                }
            }

            // Progressive widening
            while (highAvail.size < quota &&
                (primaryWindow < primaryStations.size || secondaryWindow < secondaryStations.size)
            ) {
                recomputeBuckets()
                if (highAvail.size >= quota) break
                if (primaryWindow < primaryStations.size) {
                    primaryWindow = (primaryWindow * 2).coerceAtMost(primaryStations.size)
                } else if (secondaryWindow < secondaryStations.size) {
                    secondaryWindow = (secondaryWindow * 2).coerceAtMost(secondaryStations.size)
                } else {
                    break
                }
            }
            recomputeBuckets() // final state
            return CollectedTrips(highAvailability = highAvail.toList(), skippedLowAvailability = skippedLow.toList())
        }

        // Origin side: freeBikeCount availability HIGH
        val originSide =
            collectBestPerPrimary(
                primaryStations = originsByProximityToUser,
                secondaryStations = destinationsByProximityToDestination,
                isPrimaryHigh = { it.availability.freeBikeCount.toAvailabilityLevel() == HIGH },
                secondaryFilter = { origin, dest -> origin.id != dest.id },
                buildTrip = { origin, dest ->
                    buildTrip(
                        originUser = originUser,
                        originStation = origin,
                        destinationStation = dest,
                        destination = destination,
                        userCoordinates = userCoordinates,
                        destinationCoordinates = destinationCoordinates,
                        durationCached = ::durationCached,
                    )
                },
                quota = ORIGIN_HIGH_AVAILABILITY_QUOTA,
            )

        // Destination side: emptySlotCount availability HIGH
        val destinationSide =
            collectBestPerPrimary(
                primaryStations = destinationsByProximityToDestination,
                secondaryStations = originsByProximityToUser,
                isPrimaryHigh = { it.availability.emptySlotCount.toAvailabilityLevel() == HIGH },
                secondaryFilter = { dest, origin -> dest.id != origin.id },
                buildTrip = { dest, origin ->
                    buildTrip(
                        originUser = originUser,
                        originStation = origin,
                        destinationStation = dest,
                        destination = destination,
                        userCoordinates = userCoordinates,
                        destinationCoordinates = destinationCoordinates,
                        durationCached = ::durationCached,
                    )
                },
                quota = DESTINATION_HIGH_AVAILABILITY_QUOTA,
            )

        // Merge and sort (no dedupe)
        return buildList {
            addAll(originSide.highAvailability)
            addAll(originSide.skippedLowAvailability)
            addAll(destinationSide.highAvailability)
            addAll(destinationSide.skippedLowAvailability)
        }.sortedBy { it.totalDuration }
    }

    private fun buildTrip(
        originUser: TripStep.OriginUser,
        originStation: Station,
        destinationStation: Station,
        destination: TripStep.Destination,
        userCoordinates: Coordinates,
        destinationCoordinates: Coordinates,
        durationCached: (Coordinates, Coordinates, VehicleType) -> Duration,
    ): Trip? {
        val walkToOrigin = durationCached(userCoordinates, originStation.coordinates, Legs)
        val bikeBetween = durationCached(originStation.coordinates, destinationStation.coordinates, Bike)
        val walkToDest = durationCached(destinationStation.coordinates, destinationCoordinates, Legs)

        val totalDuration: Duration = walkToOrigin.plus(bikeBetween).plus(walkToDest)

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

        val firstLeg =
            TripLeg.Defined(
                depart = originUser,
                arrival = originStationStep,
                duration = walkToOrigin,
                mode = Legs,
            )
        val secondLeg =
            TripLeg.Defined(
                depart = originStationStep,
                arrival = destinationStationStep,
                duration = bikeBetween,
                mode = Bike,
            )
        val thirdLeg =
            TripLeg.Defined(
                depart = destinationStationStep,
                arrival = destination,
                duration = walkToDest,
                mode = Legs,
            )

        return Trip(
            firstLeg = firstLeg,
            secondLeg = secondLeg,
            thirdLeg = thirdLeg,
            totalDuration = totalDuration,
        )
    }

    private data class DistanceKey(
        val from: Coordinates,
        val to: Coordinates,
    )

    private data class DurationKey(
        val from: Coordinates,
        val to: Coordinates,
        val mode: VehicleType,
    )
}

private const val ORIGIN_HIGH_AVAILABILITY_QUOTA = 20
private const val DESTINATION_HIGH_AVAILABILITY_QUOTA = 20
private const val INITIAL_WINDOW_SIZE = 10
