/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.vehiclelist.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.mobility.domain.entity.Station

@KoverExclude
data class StationUiModel(
    val walkDurationMinutes: String = "soon",
    val name: String,
    val id: String,
    val vehicleCount: Int,
)

fun Station.toUiModel(): StationUiModel =
    StationUiModel(
        name = name,
        id = id,
        vehicleCount = availability.freeBikeCount,
    )
