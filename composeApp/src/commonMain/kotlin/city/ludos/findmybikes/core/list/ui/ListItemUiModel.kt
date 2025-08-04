/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 13, 2025 by nackko.
 */

package city.ludos.findmybikes.core.list.ui

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.navigation.extension.durationTo
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.entity.Station
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Legs
import kotlin.time.Duration

@KoverExclude
data class ListItemUiModel(
    val duration: String,
    val name: String,
    val id: String,
    val availabilityCount: Int,
)

fun Station.toOriginStationUiModel(originUser: TripStep.OriginUser) =
    ListItemUiModel(
        duration =
            originUser.coordinates
                .durationTo(
                    to = coordinates,
                    by = Legs,
                ).toDisplayString(),
        name = name,
        id = id,
        availabilityCount = availability.freeBikeCount,
    )

internal fun Duration.toDisplayString(): String =
    when (inWholeMinutes) {
        in 0..59 -> "~${inWholeMinutes}min"
        else -> "> 1h"
    }
