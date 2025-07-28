/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 22, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.usecase

import city.ludos.findmybikes.core.mobility.data.datasource.toAvailabilityLevel

data class MarkerStyling(
    val borderColorHex: String,
    val fillColorHex: String,
)

class GetMarkerStylingUseCase(
    private val stylingStrategy: MarkerStylingStrategy,
) {
    operator fun invoke(
        isDarkTheme: Boolean,
        availabilityCount: Int,
    ): MarkerStyling =
        stylingStrategy.getMarkerStyling(
            isDarkTheme = isDarkTheme,
            availabilityLevel = availabilityCount.toAvailabilityLevel(),
        )
}
