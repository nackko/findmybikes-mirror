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
import MapLibre.MLNUserTrackingModeNone
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.entity.TripStepMarkerInfo
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSData
import platform.Foundation.NSExpression
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UIImage
import platform.UIKit.UIScreen

@KoverExclude
@OptIn(ExperimentalForeignApi::class)
class IosMapLibreController(
    private val map: MLNMapView,
) : MapController {
    override fun setStyle(styleUrl: MapStyleUrl) {
        map.setStyleURL(
            styleURL = NSURL(string = styleUrl.url),
        )
        map.userTrackingMode = MLNUserTrackingModeNone
    }

    override fun setCircleMarkerList(circleMarkerInfoList: List<CircleMarkerInfo>) {
        val style = map.style ?: return

        style.layerWithIdentifier(CIRCLES_LAYER_ID)?.let { layer ->
            style.removeLayer(layer)
        }
        style.sourceWithIdentifier(CIRCLES_SOURCE_ID)?.let { source ->
            style.removeSource(source)
        }

        val features = buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList = circleMarkerInfoList)

        val source =
            MLNShapeSource(
                identifier = CIRCLES_SOURCE_ID,
                features = features,
                options = null,
            )
        style.addSource(source)

        style.layerWithIdentifier(identifier = TRIP_MARKERS_LAYER_ID)?.let { originLayer ->
            style.insertLayer(layer = buildLayer(source), belowLayer = originLayer)
        } ?: run {
            style.addLayer(layer = buildLayer(source))
        }
    }

    override fun setTripStepMarkerList(tripStepMarkerList: List<TripStepMarkerInfo>) {
        val style = map.style ?: return

        // Add all unique icons to the style
        tripStepMarkerList.forEach { markerInfo ->
            if (style.imageForName(name = markerInfo.iconId) == null) {
                // Decode PNG bytes into a UIImage
                val nsData =
                    markerInfo.iconData!!.usePinned { pinned ->
                        NSData.dataWithBytes(bytes = pinned.addressOf(index = 0), length = markerInfo.iconData!!.size.toULong())
                    }
                val uiImage = UIImage.imageWithData(nsData)
                uiImage?.let { style.setImage(image = it, forName = markerInfo.iconId) }
            }
        }

        // Remove existing unified layer and source
        style.layerWithIdentifier(identifier = TRIP_MARKERS_LAYER_ID)?.let { layer -> style.removeLayer(layer = layer) }
        style.sourceWithIdentifier(identifier = TRIP_MARKERS_SOURCE_ID)?.let { source -> style.removeSource(source = source) }

        // Create features for all markers
        val features =
            tripStepMarkerList.map { markerInfo ->
                MLNPointFeature().apply {
                    setCoordinate(
                        CLLocationCoordinate2DMake(
                            latitude = markerInfo.coordinates.latitude,
                            longitude = markerInfo.coordinates.longitude,
                        ),
                    )
                    // Add properties to each feature for individual styling
                    attributes =
                        mapOf(
                            "iconId" to markerInfo.iconId,
                            "iconScale" to markerInfo.iconScaleIOS,
                            "iconOffset" to markerInfo.iconOffset.map { value -> value * TRIP_ICONS_OFFSET_SCALE_FACTOR }, // Store as array
                        )
                }
            }

        // Add unified source with all features
        val source =
            MLNShapeSource(
                identifier = TRIP_MARKERS_SOURCE_ID,
                features = features,
                options = null,
            )
        style.addSource(source = source)

        // Create unified symbol layer with data-driven styling
        val symbolLayer =
            MLNSymbolStyleLayer(
                identifier = TRIP_MARKERS_LAYER_ID,
                source = source,
            ).apply {
                // Use iconId from feature properties
                iconImageName = NSExpression.expressionForKeyPath(keyPath = "iconId")

                // Use dynamic size from feature properties
                iconScale = NSExpression.expressionForKeyPath(keyPath = "iconScale")

                // Use dynamic offset from feature properties
                iconOffset = NSExpression.expressionForKeyPath(keyPath = "iconOffset")

                // Allow overlap and ignore placement
                iconAllowsOverlap = NSExpression.expressionForConstantValue(obj = true)
                iconIgnoresPlacement = NSExpression.expressionForConstantValue(obj = true)
            }

        // Insert it above the circle layer so it's always on top
        style.layerWithIdentifier(identifier = CIRCLES_LAYER_ID)?.let { circleLayer ->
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

        val fittingCamera = map.cameraThatFitsCoordinateBounds(bounds = bounds, edgePadding = padding)

        // 5. Convert your Android‑style duration (ms) into seconds
        val durationSeconds = animationDurationMillis.toDouble() / 1_000.0

        // 6. Fly to that camera over your desired duration
        map.flyToCamera(
            camera = fittingCamera,
            withDuration = durationSeconds,
            completionHandler = null,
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

    private fun buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList: List<CircleMarkerInfo>): List<MLNPointFeature> =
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
