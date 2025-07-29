/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle

interface MapController {
    fun setStyle(styleUrl: MapStyleUrl)

    fun setMarkerList(styledMarkerList: List<MarkerLocationAndStyle>)

    fun setTripStepMarker(
        step: TripStep,
        iconData: ByteArray,
    )

    fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddingPx: Int,
    )

    fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddingPx: Int,
    )
}

internal const val CIRCLE_STROKE_WIDTH = 4.5f

internal const val TRIP_ORIGIN_STATION_ICON_OFFSET_Y = -15.0f
internal const val TRIP_DESTINATION_ICON_OFFSET_Y = -15.0f

internal const val MAX_ZOOM_OUT_LEVEL = 11.75
internal const val MAX_ZOOM_IN_LEVEL = 21.0
internal const val MIN_CIRCLE_RADIUS = 3f
internal const val MAX_CIRCLE_RADIUS = 35f

internal const val MIN_CIRCLE_STROKE_WIDTH = 2
internal const val MAX_CIRCLE_STROKE_WIDTH = 5

internal const val CIRCLES_LAYER_ID = "CIRCLE_LAYER_ID"
internal const val CIRCLES_SOURCE_ID = "CIRCLE_SOURCE_ID"
internal const val TRIP_ORIGIN_STATION_LAYER_ID = "TRIP_ORIGIN_STATION_LAYER_ID"
internal const val TRIP_DESTINATION_LAYER_ID = "TRIP_DESTINATION_LAYER_ID"
internal const val TRIP_ORIGIN_STATION_SOURCE_ID = "TRIP_ORIGIN_STATION_SOURCE_ID"
internal const val TRIP_DESTINATION_SOURCE_ID = "TRIP_DESTINATION_SOURCE_ID"
internal const val TRIP_ORIGIN_STATION_ICON_ID = "origin-station-icon"
internal const val TRIP_DESTINATION_ICON_ID = "destination-icon"
