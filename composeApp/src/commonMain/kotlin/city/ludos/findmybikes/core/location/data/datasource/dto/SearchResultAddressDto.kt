/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Address
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class SearchResultAddressDto(
    @SerialName("house_number")
    val houseNumber: String? = null,
    val road: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
)

fun SearchResultAddressDto.toDomain(): Address =
    Address(
        houseNumber = houseNumber?.takeIf { it.isNotEmpty() },
        road = road?.takeIf { it.isNotEmpty() },
        city = city?.takeIf { it.isNotEmpty() },
        state = state?.takeIf { it.isNotEmpty() },
        country = country?.takeIf { it.isNotEmpty() },
    )
