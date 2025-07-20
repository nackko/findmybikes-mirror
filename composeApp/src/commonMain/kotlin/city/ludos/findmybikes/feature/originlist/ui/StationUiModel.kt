/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originlist.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.estimateTravelDuration
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Legs
import city.ludos.findmybikes.feature.originlist.view.toDisplayString

@KoverExclude
data class StationUiModel(
    val walkDurationMinutes: String,
    val name: String,
    val id: String,
    val vehicleCount: Int,
)

fun Station.toUiModel(userCoordinates: Coordinates): StationUiModel =
    StationUiModel(
        walkDurationMinutes =
            userCoordinates
                .estimateTravelDuration(
                    to = coordinates,
                    by = Legs,
                ).toDisplayString(),
        name = name,
        id = id,
        vehicleCount = availability.freeBikeCount,
    )
