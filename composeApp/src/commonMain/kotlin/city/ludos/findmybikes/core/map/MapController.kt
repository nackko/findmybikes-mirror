/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.CameraPadding
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.entity.TripStepMarkerInfo

interface MapController {
    fun setStyle(styleUrl: MapStyleUrl)

    fun setCircleMarkerList(circleMarkerInfoList: List<CircleMarkerInfo>)

    fun setTripStepMarkerList(tripStepMarkerList: List<TripStepMarkerInfo>)

    fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    )

    fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    )
}

internal const val CIRCLE_STROKE_WIDTH = 4.5f

internal const val MAX_ZOOM_OUT_LEVEL = 11.75
internal const val MAX_ZOOM_IN_LEVEL = 21.0
internal const val MIN_CIRCLE_RADIUS = 3f
internal const val MAX_CIRCLE_RADIUS = 22.5f

internal const val MIN_CIRCLE_STROKE_WIDTH = 2
internal const val MAX_CIRCLE_STROKE_WIDTH = 5

internal const val CIRCLES_LAYER_ID = "CIRCLE_LAYER_ID"
internal const val CIRCLES_SOURCE_ID = "CIRCLE_SOURCE_ID"
internal const val TRIP_MARKERS_LAYER_ID = "TRIP_MARKERS_LAYER_ID"
internal const val TRIP_MARKERS_SOURCE_ID = "TRIP_MARKERS_SOURCE_ID"

internal const val TRIP_MARKERS_TEXT_LAYER_ID = "TRIP_MARKERS_TEXT_LAYER_ID"

const val TRIP_MARKER_TEXT_BACKGROUND_WIDTH = 200

const val TRIP_MARKER_TEXT_BACKGROUND_HEIGHT = 60

const val TRIP_MARKER_TEXT_BACKGROUND_ID = "text-background"
