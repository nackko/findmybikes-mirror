/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.data

import city.ludos.findmybikes.core.design.theme.Colors.tripOriginRecapAvailabilityCritical
import city.ludos.findmybikes.core.design.theme.Colors.tripOriginRecapAvailabilityHigh
import city.ludos.findmybikes.core.design.theme.Colors.tripOriginRecapAvailabilityLow
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.CRITICAL
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.HIGH
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel.LOW
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStyling
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStylingStrategy

class DefaultTripOriginRecapStylingStrategy : TripOriginRecapStylingStrategy {
    override fun getRecapStyling(availabilityLevel: AvailabilityLevel): TripOriginRecapStyling =
        TripOriginRecapStyling(
            availabilityColor =
                when (availabilityLevel) {
                    CRITICAL -> tripOriginRecapAvailabilityCritical
                    LOW -> tripOriginRecapAvailabilityLow
                    HIGH -> tripOriginRecapAvailabilityHigh
                },
        )
}
