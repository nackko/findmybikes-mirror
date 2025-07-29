/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.feature.triporigin.data

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStyling
import city.ludos.findmybikes.feature.originrecap.domain.usecase.TripOriginRecapStylingStrategy

fun fakeTripOriginRecapStylingStrategy(colorMap: Map<AvailabilityLevel, Color>) =
    object : TripOriginRecapStylingStrategy {
        override fun getRecapStyling(availabilityLevel: AvailabilityLevel) = TripOriginRecapStyling(colorMap[availabilityLevel]!!)
    }
