/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.domain.usecase

import city.ludos.findmybikes.core.domain.list.entity.AvailabilityLevel

fun interface TripOriginRecapStylingStrategy {
    fun getRecapStyling(availabilityLevel: AvailabilityLevel): TripOriginRecapStyling
}
