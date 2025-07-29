/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import MapLibre.MLNCircleStyleLayer
import MapLibre.MLNCoordinateBounds
import MapLibre.MLNMapView
import MapLibre.MLNPointFeature
import MapLibre.MLNShapeSource
import MapLibre.MLNSymbolStyleLayer
import MapLibre.MLNUserTrackingModeFollow
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.entity.TripStep.DestinationStation
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStation
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginUser
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGVectorMake
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSData
import platform.Foundation.NSExpression
import platform.Foundation.NSURL
import platform.Foundation.NSValue
import platform.Foundation.dataWithBytes
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UIImage
import platform.UIKit.UIScreen
import platform.UIKit.valueWithCGVector

@KoverExclude
@OptIn(ExperimentalForeignApi::class)
class IosMapLibreController(
    private val map: MLNMapView,
) : MapController {
    override fun setStyle(styleUrl: MapStyleUrl) {
        map.setStyleURL(
            styleURL = NSURL(string = styleUrl.url),
        )
    }

    override fun setMarkerList(styledMarkerList: List<MarkerLocationAndStyle>) {
        val style = map.style ?: return

        style.layerWithIdentifier(CIRCLES_LAYER_ID)?.let { layer ->
            style.removeLayer(layer)
        }
        style.sourceWithIdentifier(CIRCLES_SOURCE_ID)?.let { source ->
            style.removeSource(source)
        }

        val features = buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList)

        val source =
            MLNShapeSource(
                identifier = CIRCLES_SOURCE_ID,
                features = features,
                options = null,
            )
        style.addSource(source)

        style.layerWithIdentifier(identifier = TRIP_ORIGIN_STATION_LAYER_ID)?.let { originLayer ->
            style.insertLayer(layer = buildLayer(source), belowLayer = originLayer)
        } ?: run {
            style.addLayer(layer = buildLayer(source))
        }
    }

    override fun setTripStepMarker(
        step: TripStep,
        iconData: ByteArray,
    ) {
        val style = map.style ?: return

        val layerId =
            when (step) {
                is Destination -> TRIP_DESTINATION_LAYER_ID
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_LAYER_ID
                is OriginUser -> TODO()
            }

        val sourceId =
            when (step) {
                is Destination -> TRIP_DESTINATION_SOURCE_ID
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_SOURCE_ID
                is OriginUser -> TODO()
            }

        val iconId =
            when (step) {
                is Destination -> TRIP_DESTINATION_ICON_ID
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_ICON_ID
                is OriginUser -> TODO()
            }

        val iconOffsetY =
            when (step) {
                is Destination -> TRIP_DESTINATION_ICON_OFFSET_Y
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_ICON_OFFSET_Y
                is OriginUser -> TODO()
            } * TRIP_ICONS_OFFSET_SCALE_FACTOR

        val iconiOSScale =
            when (step) {
                is Destination -> TRIP_DESTINATION_ICON_SCALE
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_ICON_SCALE
                is OriginUser -> TODO()
            }

        // Decode PNG bytes into a UIImage
        val nsData =
            iconData.usePinned { pinned ->
                NSData.dataWithBytes(pinned.addressOf(0), iconData.size.toULong())
            }
        val uiImage = UIImage.imageWithData(nsData) ?: return

        if (style.imageForName(iconId) == null) {
            style.setImage(uiImage, iconId)
        }

        // Remove any existing origin source/layer
        style.layerWithIdentifier(layerId)?.let { style.removeLayer(it) }
        style.sourceWithIdentifier(sourceId)?.let { style.removeSource(it) }

        // Create a point feature & source
        val feature =
            MLNPointFeature().apply {
                setCoordinate(
                    CLLocationCoordinate2DMake(
                        latitude = step.coordinates.latitude,
                        longitude = step.coordinates.longitude,
                    ),
                )
            }
        val source =
            MLNShapeSource(
                identifier = sourceId,
                features = listOf(feature),
                options = null,
            )
        style.addSource(source)

        // Build the symbol layer
        val symbolLayer =
            MLNSymbolStyleLayer(
                identifier = layerId,
                source = source,
            ).apply {
                iconImageName = NSExpression.expressionForConstantValue(iconId)
                iconScale = NSExpression.expressionForConstantValue(iconiOSScale)
                iconOffset =
                    NSExpression.expressionForConstantValue(
                        NSValue.valueWithCGVector(
                            CGVectorMake(
                                0.0,
                                (iconOffsetY).toDouble(),
                            ),
                        ),
                    )
            }

        // Insert it above the circle layer so it’s always on top
        style.layerWithIdentifier(CIRCLES_LAYER_ID)?.let { circleLayer ->
            style.insertLayer(symbolLayer, aboveLayer = circleLayer)
        }
    }

    override fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddingPx: Int,
    ) {
        map.style ?: return

        val bounds = calculateBounds(coordinateListToFrame)

        // Convert paddingPx to UIEdgeInsets
        val screenScale = UIScreen.mainScreen.scale
        val paddingPoints = paddingPx.toDouble() / screenScale

        val padding =
            UIEdgeInsetsMake(
                top = paddingPoints,
                left = paddingPoints,
                bottom = paddingPoints,
                right = paddingPoints,
            )

        map.setVisibleCoordinateBounds(
            bounds = bounds,
            edgePadding = padding,
            animated = true,
        )
    }

    override fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddingPx: Int,
    ) {
        map.style ?: return

        map.userLocation?.location?.coordinate?.let { userCoordinate ->
            val userLat = userCoordinate.useContents { latitude }
            val userLon = userCoordinate.useContents { longitude }

            animateToFrame(
                coordinateListToFrame =
                    listOf(
                        Coordinates(userLat, userLon),
                        toFrame,
                    ),
                animationDurationMillis = animationDurationMillis,
                paddingPx = paddingPx,
            )
        }
    }

    private fun calculateBounds(coordinateList: List<Coordinates>): CValue<MLNCoordinateBounds> {
        require(coordinateList.isNotEmpty()) { "Coordinates list cannot be empty" }

        val first = coordinateList.first()
        var minLat = first.latitude
        var maxLat = first.latitude
        var minLon = first.longitude
        var maxLon = first.longitude

        coordinateList.forEach { coord ->
            minLat = minOf(minLat, coord.latitude)
            maxLat = maxOf(maxLat, coord.latitude)
            minLon = minOf(minLon, coord.longitude)
            maxLon = maxOf(maxLon, coord.longitude)
        }

        return cValue<MLNCoordinateBounds> {
            sw.latitude = minLat
            sw.longitude = minLon
            ne.latitude = maxLat
            ne.longitude = maxLon
        }
    }

    private fun buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList: List<MarkerLocationAndStyle>): List<MLNPointFeature> =
        styledMarkerList.map { marker ->
            val coordinate =
                CLLocationCoordinate2DMake(
                    latitude = marker.location.latitude,
                    longitude = marker.location.longitude,
                )

            MLNPointFeature().apply {
                setCoordinate(coordinate)

                attributes =
                    mapOf(
                        "fillColor" to marker.style.fillColorHex,
                        "strokeColor" to marker.style.borderColorHex,
                        "strokeWidth" to CIRCLE_STROKE_WIDTH,
                    )
            }
        }

    private fun buildLayer(source: MLNShapeSource): MLNCircleStyleLayer =
        MLNCircleStyleLayer(identifier = CIRCLES_LAYER_ID, source = source).apply {
            circleColor = NSExpression.expressionForKeyPath("fillColor")
            circleStrokeColor = NSExpression.expressionForKeyPath("strokeColor")

            val strokeWidthStops =
                mapOf(
                    MAX_ZOOM_OUT_LEVEL to MIN_CIRCLE_STROKE_WIDTH,
                    MAX_ZOOM_IN_LEVEL to MAX_CIRCLE_STROKE_WIDTH,
                )

            circleStrokeWidth =
                NSExpression.expressionForFunction(
                    "mgl_interpolate:withCurveType:parameters:stops:",
                    arguments =
                        listOf(
                            NSExpression.expressionForVariable("zoomLevel"),
                            NSExpression.expressionForConstantValue("linear"),
                            NSExpression.expressionForConstantValue(null),
                            NSExpression.expressionForConstantValue(strokeWidthStops),
                        ),
                )

            val radiusStops =
                mapOf(
                    MAX_ZOOM_OUT_LEVEL to MIN_CIRCLE_RADIUS,
                    MAX_ZOOM_IN_LEVEL to MAX_CIRCLE_RADIUS,
                )
            circleRadius =
                NSExpression.expressionForFunction(
                    "mgl_interpolate:withCurveType:parameters:stops:",
                    arguments =
                        listOf(
                            NSExpression.expressionForVariable("zoomLevel"),
                            NSExpression.expressionForConstantValue("linear"),
                            NSExpression.expressionForConstantValue(null),
                            NSExpression.expressionForConstantValue(radiusStops),
                        ),
                )
        }

    internal fun startUserLocationTracking() {
        map.showsUserLocation = true
        map.userTrackingMode = MLNUserTrackingModeFollow
    }
}

private const val TRIP_ORIGIN_STATION_ICON_SCALE = 0.4
private const val TRIP_DESTINATION_ICON_SCALE = 0.6

private const val TRIP_ICONS_OFFSET_SCALE_FACTOR = 3
