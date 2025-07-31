/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.data.datasource.dto.LocationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleDto
import city.ludos.findmybikes.core.mobility.domain.entity.Location
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkStatus
import city.ludos.findmybikes.core.mobility.domain.entity.PaymentMethod
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.core.mobility.domain.entity.Vehicle
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.LOW
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun MobilityNetworkStatusResponseDto.toDomain(): MobilityNetworkStatus = network.toDomain()

fun MobilityNetworkListResponseDto.toDomain(): List<MobilityNetworkLocation> = networkList.map { it.toDomain() }

fun MobilityNetworkDto.toDomain(): MobilityNetworkLocation =
    MobilityNetworkLocation(
        id = id,
        name = name,
        href = href,
        location = Coordinates(latitude = location.latitude, longitude = location.longitude),
        city = location.city,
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

fun LocationDto.toDomain(): Location =
    Location(
        coordinates = Coordinates(latitude = latitude, longitude = longitude),
        city = city,
    )

@OptIn(ExperimentalTime::class)
fun StationDto.toDomain(): Station =
    Station(
        id = id,
        name = name,
        coordinates = Coordinates(latitude = latitude, longitude = longitude),
        availability =
            StationAvailability(
                freeBikeCount = freeBikeCount,
                emptySlotCount = emptySlotCount,
                totalSlotCount = extra.totalSlotCount ?: 0,
                hasEbike = extra.hasEbikes ?: false,
                availableEbikeCount = extra.ebikeCount ?: 0,
            ),
        timestamp =
            Instant.parse(
                input =
                    timestamp.replace(
                        regex = Regex(pattern = DOUBLE_ZULU_REMOVE_REGEX),
                        replacement = "$1",
                    ),
            ),
        lastUpdated = Instant.fromEpochMilliseconds(epochMilliseconds = extra.lastUpdated ?: 0),
        paymentMethodList =
            extra.paymentMethodList?.map { paymentMethodDto ->
                PaymentMethod.fromString(value = paymentMethodDto)
            } ?: emptyList(),
        hasPaymentTerminal = extra.hasPaymentTerminal ?: false,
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
