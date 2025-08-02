/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 14, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.originlist.ui

import city.ludos.findmybikes.feature.originlist.ui.StationUiModel

fun dummyStationList() =
    listOf(
        StationUiModel(
            walkDuration = "2",
            name = "Station 1",
            id = "id1",
            vehicleCount = 4,
        ),
        StationUiModel(
            walkDuration = "12",
            name = "Station 2",
            id = "id2",
            vehicleCount = 3,
        ),
        StationUiModel(
            walkDuration = "10",
            name = "Station Three",
            id = "id3",
            vehicleCount = 0,
        ),
    )
