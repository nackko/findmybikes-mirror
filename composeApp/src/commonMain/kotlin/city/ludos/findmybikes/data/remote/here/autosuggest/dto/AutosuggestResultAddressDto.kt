/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 21, 2025 by nackko.
 */

package city.ludos.findmybikes.data.remote.here.autosuggest.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Address
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class AutosuggestResultAddressDto(
    val label: String? = null,
    val houseNumber: String? = null,
    val street: String? = null,
    val city: String? = null,
    val state: String? = null,
    val countryName: String? = null,
)

@KoverExclude
fun AutosuggestResultAddressDto.toDomain(): Address =
    Address(
        completeString = label,
        houseNumber = houseNumber,
        road = street,
        city = city,
        state = state,
        country = countryName,
    )
