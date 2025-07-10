/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.datasource.dto

import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.VehicleExtraDto
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal fun dummyVehicleDto() =
    VehicleDto(
        id = "veh-1",
        latitude = 5.0,
        longitude = 6.0,
        timestamp = "1970-01-01T00:00:00+00:00",
        kind = "bike",
        extra = VehicleExtraDto(uid = "u1", isOnline = true),
    )
