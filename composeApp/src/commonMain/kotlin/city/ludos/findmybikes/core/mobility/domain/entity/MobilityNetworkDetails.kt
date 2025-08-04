/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates

@KoverExclude
data class MobilityNetworkDetails(
    val id: String,
    val name: String,
    val href: String,
    val location: Coordinates,
    val city: String,
    val country: String,
)
