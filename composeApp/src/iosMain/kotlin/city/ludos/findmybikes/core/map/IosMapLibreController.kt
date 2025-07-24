/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import MapLibre.MLNCircleStyleLayer
import MapLibre.MLNMapView
import MapLibre.MLNPointFeature
import MapLibre.MLNShapeSource
import MapLibre.MLNSymbolStyleLayer
import MapLibre.MLNUserTrackingModeFollow
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.MAX_RADIUS
import city.ludos.findmybikes.feature.map.MAX_ZOOM_IN
import city.ludos.findmybikes.feature.map.MAX_ZOOM_OUT
import city.ludos.findmybikes.feature.map.MIN_RADIUS
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSData
import platform.Foundation.NSExpression
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.UIKit.UIImage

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

        style.addLayer(buildLayer(source))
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
            }

        // Insert it above the circle layer so it’s always on top
        style.insertLayer(symbolLayer, aboveLayer = style.layerWithIdentifier(CIRCLES_LAYER_ID)!!)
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
                        "strokeWidth" to MARKER_STROKE_WIDTH,
                    )
            }
        }

    private fun buildLayer(source: MLNShapeSource): MLNCircleStyleLayer =
        MLNCircleStyleLayer(identifier = CIRCLES_LAYER_ID, source = source).apply {
            circleColor = NSExpression.expressionForKeyPath("fillColor")
            circleStrokeColor = NSExpression.expressionForKeyPath("strokeColor")
            circleStrokeWidth = NSExpression.expressionForKeyPath("strokeWidth")

            val stops =
                mapOf(
                    MAX_ZOOM_OUT to MIN_RADIUS,
                    MAX_ZOOM_IN to MAX_RADIUS,
                )
            circleRadius =
                NSExpression.expressionForFunction(
                    "mgl_interpolate:withCurveType:parameters:stops:",
                    arguments =
                        listOf(
                            NSExpression.expressionForVariable("zoomLevel"),
                            NSExpression.expressionForConstantValue("linear"),
                            NSExpression.expressionForConstantValue(null),
                            NSExpression.expressionForConstantValue(stops),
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
private const val CIRCLES_SOURCE_ID = "SOURCE_ID"

private const val MARKER_STROKE_WIDTH = 3
