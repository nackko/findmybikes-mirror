/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.favorite.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates

@KoverExclude
data class Favorite(
    val id: String,
    val name: String,
    val displayName: String,
    val uiIndex: Int,
    val coordinates: Coordinates,
)
