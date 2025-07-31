/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class SearchResultLocationDto(
    @SerialName("osm_id")
    val id: String,
    val lat: String,
    val lon: String,
    val name: String,
    val address: SearchResultAddressDto? = null,
)

fun SearchResultLocationDto.toDomain(): SearchResult =
    SearchResult(
        id = id,
        coordinates =
            Coordinates(
                latitude = lat.toDoubleOrNull() ?: 0.0,
                longitude = lon.toDoubleOrNull() ?: 0.0,
            ),
        name = name.ifEmpty { null },
        address =
            Address(
                houseNumber = address?.houseNumber?.takeIf { it.isNotEmpty() },
                road = address?.road?.takeIf { it.isNotEmpty() },
                city = address?.city?.takeIf { it.isNotEmpty() },
                state = address?.state?.takeIf { it.isNotEmpty() },
                country = address?.country?.takeIf { it.isNotEmpty() },
            ),
    )
