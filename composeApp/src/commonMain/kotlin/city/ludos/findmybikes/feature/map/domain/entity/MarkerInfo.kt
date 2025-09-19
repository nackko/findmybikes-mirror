/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 30, 2025 by nackko.
 */

package city.ludos.findmybikes.feature.map.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.feature.map.domain.usecase.MarkerStyling

@KoverExclude
data class CircleMarkerInfo(
    val location: Coordinates,
    val style: MarkerStyling,
)

@KoverExclude
data class TripStepMarkerInfo(
    val coordinates: Coordinates,
    var iconData: ByteArray? = null,
    val iconResourcePath: String,
    val iconSize: Float,
    val iconScaleIOS: Float,
    val iconOffsetY: Float,
    val text: String? = null,
) {
    val iconOffset: List<Float> get() = listOf(0.0f, iconOffsetY)
    val iconId: String
        get() = iconResourcePath

    @KoverExclude
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false

        other as TripStepMarkerInfo

        if (coordinates != other.coordinates) return false
        if (iconResourcePath != other.iconResourcePath) return false
        if (!iconData.contentEquals(other.iconData)) return false

        return true
    }

    @KoverExclude
    override fun hashCode(): Int {
        var result = coordinates.hashCode()
        result = 31 * result + iconResourcePath.hashCode()
        result = 31 * result + iconData.contentHashCode()
        return result
    }
}
