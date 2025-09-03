/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.SearchResult
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@KoverExclude
@OptIn(ExperimentalTime::class)
data class Station(
    val id: String,
    val name: String,
    val coordinates: Coordinates,
    val availability: StationAvailability,
    val lastUpdatedRemote: Instant, // when was the data updated on the remote
)

fun Station.toSearchResult(): SearchResult =
    SearchResult.Station(
        id = id,
        coordinates = coordinates,
        name = name,
    )
