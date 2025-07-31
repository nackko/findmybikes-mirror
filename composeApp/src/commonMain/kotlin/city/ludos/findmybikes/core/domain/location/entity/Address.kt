/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class Address(
    val houseNumber: String? = null,
    val road: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
)

fun Address.toCompleteString() =
    "$houseNumber " +
        listOfNotNull(
            road?.takeIf { it.isNotEmpty() },
            city?.takeIf { it.isNotEmpty() },
            state?.takeIf { it.isNotEmpty() },
            country?.takeIf { it.isNotEmpty() },
        ).joinToString(", ")

fun Address.toHouseNumberAndRoadString() =
    "$houseNumber " +
        listOfNotNull(
            road?.takeIf { it.isNotEmpty() },
        ).joinToString(" ")
