/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
sealed class SearchResult {
    abstract val id: String
    abstract val coordinates: Coordinates

    @KoverExclude
    data class Place(
        override val id: String,
        override val coordinates: Coordinates,
        val name: String,
        val address: city.ludos.findmybikes.core.domain.location.entity.Address?,
    ) : SearchResult()

    @KoverExclude
    data class Station(
        override val id: String,
        override val coordinates: Coordinates,
        val name: String,
    ) : SearchResult()

    @KoverExclude
    data class Address(
        override val coordinates: Coordinates,
        override val id: String,
        val address: city.ludos.findmybikes.core.domain.location.entity.Address?,
    ) : SearchResult()
}
