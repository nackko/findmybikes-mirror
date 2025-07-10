/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.datasource.dto

import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.StationExtraDto
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
internal fun dummyStationDto() =
    StationDto(
        id = "st-1",
        name = "Station One",
        latitude = 3.0,
        longitude = 4.0,
        timestamp = "1970-01-01T00:00:00+00:00",
        freeBikeCount = 5,
        emptySlotCount = 10,
        extra =
            StationExtraDto(
                lastUpdated = 0L,
                hasEbikes = true,
                ebikeCount = 2,
                paymentMethodList = listOf("key", "creditCard"),
                hasPaymentTerminal = false,
                totalSlotCount = 15,
            ),
    )
