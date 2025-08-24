/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 23, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.domain.entity

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails

internal fun dummyMobilityNetworkDetailsList(): List<MobilityNetworkDetails> =
    listOf(
        MobilityNetworkDetails(
            id = "id1",
            name = "Name1",
            location = Coordinates(1.0, 2.0),
            city = "City1",
            country = "Country1",
        ),
        MobilityNetworkDetails(
            id = "id2",
            name = "Name2",
            location = Coordinates(3.0, 4.0),
            city = "City2",
            country = "Country2",
        ),
    )
