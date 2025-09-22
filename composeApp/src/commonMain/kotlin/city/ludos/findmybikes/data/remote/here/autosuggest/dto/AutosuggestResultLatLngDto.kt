/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.data.remote.here.autosuggest.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class AutosuggestResultLatLngDto(
    val lat: Double,
    val lng: Double,
)

@KoverExclude
fun AutosuggestResultLatLngDto.toDomain() =
    Coordinates(
        latitude = lat,
        longitude = lng,
    )
