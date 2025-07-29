/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class Trip(
    val origin: TripStep.OriginUser,
    val originStation: TripStep.OriginStation?,
    val destinationStation: TripStep.DestinationStation?,
    val destination: TripStep.Destination,
)
