/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data

import city.ludos.findmybikes.core.data.database.Mobility_network
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel.LOW
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleDto
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.core.mobility.domain.entity.Vehicle
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import city.ludos.findmybikes.core.data.database.Station as DatabaseStation

fun MobilityNetworkStatusResponseDto.toDomain(): MobilityNetworkStatus = network.toDomain()

fun MobilityNetworkListResponseDto.toDomain(): List<MobilityNetworkDetails> = networkList.map { it.toDomain() }

fun MobilityNetworkDto.toDomain(): MobilityNetworkDetails =
    MobilityNetworkDetails(
        id = id,
        name = name,
        location = Coordinates(latitude = location.latitude, longitude = location.longitude),
        city = location.city,
        country = location.country,
    )

fun MobilityNetworkStatusDto.toDomain(): MobilityNetworkStatus =
    MobilityNetworkStatus(
        id = id,
        stationList = stationList.map { stationDto -> stationDto.toDomain() },
        freeFloatingVehicleList =
            vehicleList?.map { vehicleDto ->
                vehicleDto.toDomain()
            } ?: emptyList(),
    )

@OptIn(ExperimentalTime::class)
fun StationDto.toDomain(): Station =
    Station(
        id = id,
        name = name.orEmpty(),
        coordinates = Coordinates(latitude = latitude ?: 0.0, longitude = longitude ?: 0.0),
        availability =
            StationAvailability(
                freeBikeCount = freeBikeCount ?: 0,
                emptySlotCount = emptySlotCount ?: 0,
                totalSlotCount = extra.totalSlotCount ?: 0,
                availableEbikeCount = extra.ebikeCount ?: 0,
            ),
        lastUpdatedRemote =
            Instant.fromEpochMilliseconds(
                epochMilliseconds =
                    extra.lastUpdated ?: Instant
                        .parse(
                            input =
                                timestamp.orEmpty().replace(
                                    regex = Regex(pattern = DOUBLE_ZULU_REMOVE_REGEX),
                                    replacement = "$1",
                                ),
                        ).toEpochMilliseconds(),
            ),
    )

fun Mobility_network.toDomain(): MobilityNetworkDetails =
    MobilityNetworkDetails(
        id = id,
        name = name,
        location =
            Coordinates(
                latitude = latitude,
                longitude = longitude,
            ),
        city = city,
        country = country,
    )

@OptIn(ExperimentalTime::class)
fun DatabaseStation.toDomain(): Station =
    Station(
        id = station_id,
        name = name,
        coordinates =
            Coordinates(
                latitude = latitude,
                longitude = longitude,
            ),
        availability =
            StationAvailability(
                freeBikeCount = free_bike_count.toInt(),
                emptySlotCount = empty_slot_count.toInt(),
                totalSlotCount = total_slot_count.toInt(),
                availableEbikeCount = available_ebike_count.toInt(),
            ),
        lastUpdatedRemote = Instant.fromEpochMilliseconds(epochMilliseconds = last_updated_remote),
    )

fun Int.toAvailabilityLevel(): AvailabilityLevel =
    when (this) {
        in CRITICAL_AVAILABILITY_RANGE -> CRITICAL
        in LOW_AVAILABILITY_RANGE -> LOW
        else -> HIGH
    }

@OptIn(ExperimentalTime::class)
fun VehicleDto.toDomain() =
    Vehicle(
        id = id,
        coordinates = Coordinates(latitude = latitude, longitude = longitude),
        type = VehicleType.fromString(value = kind),
        isOnline = extra.isOnline,
        lastUpdated =
            Instant.parse(
                input =
                    timestamp.replace(
                        regex = Regex(pattern = DOUBLE_ZULU_REMOVE_REGEX),
                        replacement = "$1",
                    ),
            ),
    )

private const val DOUBLE_ZULU_REMOVE_REGEX = "([+-]\\d{2}:\\d{2})Z$"

private const val CRITICAL_AVAILABILITY_COUNT_UPPER_BOUND = 1
private const val LOW_AVAILABILITY_COUNT_UPPER_BOUND = 4

private val CRITICAL_AVAILABILITY_RANGE = IntRange(start = 0, endInclusive = CRITICAL_AVAILABILITY_COUNT_UPPER_BOUND)
private val LOW_AVAILABILITY_RANGE =
    IntRange(start = CRITICAL_AVAILABILITY_COUNT_UPPER_BOUND + 1, endInclusive = LOW_AVAILABILITY_COUNT_UPPER_BOUND)
