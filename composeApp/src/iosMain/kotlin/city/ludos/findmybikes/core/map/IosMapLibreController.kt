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
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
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

        style.layerWithIdentifier(identifier = ORIGIN_LAYER_ID)?.let { originLayer ->
            style.insertLayer(layer = buildLayer(source), belowLayer = originLayer)
        } ?: run {
            style.addLayer(layer = buildLayer(source))
        }
    }

    override fun setTripOriginMarker(
        origin: Coordinates,
        iconData: ByteArray,
    ) {
        val style = map.style ?: return

        // Decode PNG bytes into a UIImage
        val nsData =
            iconData.usePinned { pinned ->
                NSData.dataWithBytes(pinned.addressOf(0), iconData.size.toULong())
            }
        val uiImage = UIImage.imageWithData(nsData) ?: return
        style.setImage(uiImage, ORIGIN_ICON_ID)

        // Remove any existing origin source/layer
        style.layerWithIdentifier(ORIGIN_LAYER_ID)?.let { style.removeLayer(it) }
        style.sourceWithIdentifier(ORIGIN_SOURCE_ID)?.let { style.removeSource(it) }

        // Create a point feature & source
        val feature =
            MLNPointFeature().apply {
                setCoordinate(
                    CLLocationCoordinate2DMake(
                        latitude = origin.latitude,
                        longitude = origin.longitude,
                    ),
                )
            }
        val source =
            MLNShapeSource(
                identifier = ORIGIN_SOURCE_ID,
                features = listOf(feature),
                options = null,
            )
        style.addSource(source)

        // Build the symbol layer
        val symbolLayer =
            MLNSymbolStyleLayer(
                identifier = ORIGIN_LAYER_ID,
                source = source,
            ).apply {
                iconImageName = NSExpression.expressionForConstantValue(ORIGIN_ICON_ID)
                iconScale = NSExpression.expressionForConstantValue(ORIGIN_ICON_SCALE)
                iconOffset =
                    NSExpression.expressionForConstantValue(
                        NSValue.valueWithCGVector(
                            CGVectorMake(
                                0.0,
                                (TRIP_ORIGIN_ICON_OFFSET_Y * TRIP_ORIGIN_ICON_OFFSET_SCALE_FACTOR).toDouble(),
                            ),
                        ),
                    )
            }

        // Insert it above the circle layer so it’s always on top
        style.layerWithIdentifier(CIRCLES_LAYER_ID)?.let { circleLayer ->
            style.insertLayer(symbolLayer, aboveLayer = circleLayer)
        }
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

            // Create coordinates array
            val bounds =
                cValue<MLNCoordinateBounds> {
                    sw.latitude = minOf(userLat, toFrame.latitude)
                    sw.longitude = minOf(userLon, toFrame.longitude)
                    ne.latitude = maxOf(userLat, toFrame.latitude)
                    ne.longitude = maxOf(userLon, toFrame.longitude)
                }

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

private const val ORIGIN_ICON_ID = "origin-icon"
private const val ORIGIN_ICON_SCALE = 0.4
private const val ORIGIN_SOURCE_ID = "ORIGIN_SOURCE_ID"
private const val ORIGIN_LAYER_ID = "ORIGIN_LAYER_ID"

private const val CIRCLES_LAYER_ID = "LAYER_ID"

private const val TRIP_ORIGIN_ICON_OFFSET_SCALE_FACTOR = 3
private const val CIRCLES_SOURCE_ID = "SOURCE_ID"
