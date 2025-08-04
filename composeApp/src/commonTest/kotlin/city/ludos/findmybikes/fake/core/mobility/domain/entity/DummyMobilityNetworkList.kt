/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.domain.entity

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails

internal fun dummyNetworkList() =
    listOf(
        MobilityNetworkDetails(
            id = "far",
            name = "Far",
            href = "h://far",
            location = Coordinates(5.0, 0.0),
            city = "C1",
            country = "Country1",
        ),
        MobilityNetworkDetails(
            id = "near",
            name = "Near",
            href = "h://near",
            location = Coordinates(1.0, 0.0),
            city = "C2",
            country = "Country2",
        ),
    )
