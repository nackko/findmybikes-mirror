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
import MapLibre.MLNUserTrackingModeFollow
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.MAX_RADIUS
import city.ludos.findmybikes.feature.map.MAX_ZOOM_IN
import city.ludos.findmybikes.feature.map.MAX_ZOOM_OUT
import city.ludos.findmybikes.feature.map.MIN_RADIUS
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSExpression
import platform.Foundation.NSURL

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

        style.layerWithIdentifier(LAYER_ID)?.let { layer ->
            style.removeLayer(layer)
        }
        style.sourceWithIdentifier(SOURCE_ID)?.let { source ->
            style.removeSource(source)
        }

        val features = buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList)

        val source =
            MLNShapeSource(
                identifier = SOURCE_ID,
                features = features,
                options = null,
            )
        style.addSource(source)

        style.addLayer(buildLayer(source))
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
        MLNCircleStyleLayer(identifier = LAYER_ID, source = source).apply {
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

private const val LAYER_ID = "LAYER_ID"
private const val SOURCE_ID = "SOURCE_ID"

private const val MARKER_STROKE_WIDTH = 3
