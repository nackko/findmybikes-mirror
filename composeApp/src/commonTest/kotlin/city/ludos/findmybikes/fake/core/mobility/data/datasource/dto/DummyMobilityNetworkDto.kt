/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.datasource.dto

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkDto

internal fun dummyMobilityNetworkDto() =
    MobilityNetworkDto(
        id = "id",
        name = "name",
        location = dummyLocationDto(),
        href = "https://gitlab.ludos.city/nackko/findmybikes",
        companyList = listOf("Sony", "Dyson"),
        stationList = listOf(dummyStationDto()),
        vehicleList = listOf(dummyVehicleDto()),
    )
