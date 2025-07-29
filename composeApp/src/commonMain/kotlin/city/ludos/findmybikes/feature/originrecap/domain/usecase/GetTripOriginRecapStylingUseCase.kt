/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 28, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.originrecap.domain.usecase

import androidx.compose.ui.graphics.Color
import city.ludos.findmybikes.feature.originlist.domain.entity.AvailabilityLevel

data class TripOriginRecapStyling(
    val availabilityColor: Color,
)

class GetTripOriginRecapStylingUseCase(
    private val stylingStrategy: TripOriginRecapStylingStrategy,
) {
    operator fun invoke(availabilityLevel: AvailabilityLevel): TripOriginRecapStyling =
        stylingStrategy.getRecapStyling(
            availabilityLevel = availabilityLevel,
        )
}
