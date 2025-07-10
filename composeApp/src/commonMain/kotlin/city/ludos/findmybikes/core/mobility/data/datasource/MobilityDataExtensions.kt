/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource

import city.ludos.findmybikes.core.mobility.data.datasource.dto.LocationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkStatusResponseDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleDto
import city.ludos.findmybikes.core.mobility.domain.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.Location
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.entity.PaymentMethod
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.core.mobility.domain.entity.Vehicle
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

fun MobilityNetworkStatusResponseDto.toDomain(): MobilityNetwork = network.toDomain()

fun MobilityNetworkDto.toDomain(): MobilityNetwork =
    MobilityNetwork(
        id = id,
        name = name,
        location = location.toDomain(),
        companyList = companyList,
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
        country = country,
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
