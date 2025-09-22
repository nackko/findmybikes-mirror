/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

fun Address.toCompleteDisplayString() =
    completeString
        ?: (
            "$houseNumber " +
                listOfNotNull(
                    road?.takeIf { it.isNotEmpty() },
                    city?.takeIf { it.isNotEmpty() },
                    state?.takeIf { it.isNotEmpty() },
                    country?.takeIf { it.isNotEmpty() },
                ).joinToString(separator = ", ")
        )

fun Address.toCompleteString() =
    listOf(
        houseNumber,
        road,
        city,
        state,
        country,
    ).joinToString(separator = "|")

fun String.toAddress(): Address {
    val parts = split("|")
    return Address(
        houseNumber = parts.getOrNull(index = 0)?.takeIf { it.isNotBlank() },
        road = parts.getOrNull(index = 1)?.takeIf { it.isNotBlank() },
        city = parts.getOrNull(index = 2)?.takeIf { it.isNotBlank() },
        state = parts.getOrNull(index = 3)?.takeIf { it.isNotBlank() },
        country = parts.getOrNull(index = 4)?.takeIf { it.isNotBlank() },
    )
}

fun Address.toHouseNumberAndRoadDisplayString() =
    if (houseNumber == null || road == null) {
        completeString?.extractStreetAndCity().orEmpty()
    } else {
        listOf(
            houseNumber,
            road.takeIf { it.isNotEmpty() },
        ).joinToString(separator = " ")
    }

private fun String.extractStreetAndCity(): String? {
    val parts = this.split(",").map { it.trim() }
    return if (parts.size >= 3) {
        "${parts[1]}, ${parts[2]}"
    } else {
        null
    }
}
