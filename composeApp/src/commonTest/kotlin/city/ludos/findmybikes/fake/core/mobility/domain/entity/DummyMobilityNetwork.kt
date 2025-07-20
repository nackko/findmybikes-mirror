/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.domain.entity

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.Location
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetwork
import city.ludos.findmybikes.core.mobility.domain.entity.PaymentMethod
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.StationAvailability
import city.ludos.findmybikes.core.mobility.domain.entity.Vehicle
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
internal fun dummyMobilityNetworkSingleStation() =
    MobilityNetwork(
        id = "net-1",
        name = "TestNet",
        location =
            Location(
                coordinates = Coordinates(latitude = 45.53543, longitude = -73.58220),
                city = "TestVille",
                country = "TestLand",
            ),
        companyList = listOf("Co1", "Co2"),
        stationList =
            listOf(
                Station(
                    id = "st-1",
                    name = "Station One",
                    coordinates = Coordinates(latitude = 45.53800, longitude = -73.57900),
                    availability =
                        StationAvailability(
                            freeBikeCount = 5,
                            emptySlotCount = 10,
                            totalSlotCount = 15,
                            hasEbike = true,
                            availableEbikeCount = 2,
                        ),
                    timestamp = Instant.fromEpochMilliseconds(0),
                    lastUpdated = Instant.fromEpochMilliseconds(0),
                    paymentMethodList = listOf(PaymentMethod.Key, PaymentMethod.Unknown("giftcard")),
                    hasPaymentTerminal = false,
                ),
            ),
        freeFloatingVehicleList =
            listOf(
                Vehicle(
                    id = "veh-1",
                    coordinates = Coordinates(latitude = 45.53200, longitude = -73.58500),
                    type = VehicleType.Bike,
                    isOnline = true,
                    lastUpdated = Instant.fromEpochMilliseconds(0),
                ),
            ),
    )

@OptIn(ExperimentalTime::class)
internal fun dummyMobilityNetworkMultipleStations() =
    MobilityNetwork(
        id = "net-1",
        name = "TestNet",
        location =
            Location(
                coordinates = Coordinates(latitude = 1.0, longitude = 2.0),
                city = "TestVille",
                country = "TestLand",
            ),
        companyList = listOf("Co1", "Co2"),
        stationList =
            listOf(
                Station(
                    id = "st-1",
                    name = "Station One",
                    coordinates = Coordinates(3.0, 4.0),
                    availability =
                        StationAvailability(
                            freeBikeCount = 5,
                            emptySlotCount = 10,
                            totalSlotCount = 15,
                            hasEbike = true,
                            availableEbikeCount = 2,
                        ),
                    timestamp = Instant.fromEpochMilliseconds(0),
                    lastUpdated = Instant.fromEpochMilliseconds(0),
                    paymentMethodList = emptyList(),
                    hasPaymentTerminal = false,
                ),
                Station(
                    id = "st-2",
                    name = "Station Two",
                    coordinates = Coordinates(5.0, 6.0),
                    availability =
                        StationAvailability(
                            freeBikeCount = 3,
                            emptySlotCount = 7,
                            totalSlotCount = 10,
                            hasEbike = false,
                            availableEbikeCount = 0,
                        ),
                    timestamp = Instant.fromEpochMilliseconds(0),
                    lastUpdated = Instant.fromEpochMilliseconds(0),
                    paymentMethodList = emptyList(),
                    hasPaymentTerminal = true,
                ),
                Station(
                    id = "st-3",
                    name = "Station Three",
                    coordinates = Coordinates(7.0, 8.0),
                    availability =
                        StationAvailability(
                            freeBikeCount = 0,
                            emptySlotCount = 12,
                            totalSlotCount = 12,
                            hasEbike = true,
                            availableEbikeCount = 0,
                        ),
                    timestamp = Instant.fromEpochMilliseconds(0),
                    lastUpdated = Instant.fromEpochMilliseconds(0),
                    paymentMethodList = emptyList(),
                    hasPaymentTerminal = false,
                ),
            ),
        freeFloatingVehicleList = emptyList(),
    )
