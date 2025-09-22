/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.data.remote.here.autosuggest.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class AutosuggestResultDto(
    val title: String,
    val id: String,
    val address: AutosuggestResultAddressDto? = null,
    @SerialName("position")
    val coordinates: AutosuggestResultLatLngDto? = null,
)

@KoverExclude
fun AutosuggestResultDto.toDomain(): SearchResult =
    SearchResult.Place(
        id = id,
        coordinates = (coordinates?.toDomain()) ?: Coordinates(0.0, 0.0),
        name = title,
        address = address?.toDomain(),
    )
