/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.location.LocationComponent
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.expressions.Expression.interpolate
import org.maplibre.android.style.expressions.Expression.linear
import org.maplibre.android.style.expressions.Expression.literal
import org.maplibre.android.style.expressions.Expression.stop
import org.maplibre.android.style.expressions.Expression.zoom
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.iconOffset
import org.maplibre.android.style.layers.PropertyFactory.iconSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point

@KoverExclude
class AndroidMapLibreController(
    private val mapView: MapView,
    private val map: MapLibreMap,
) : MapController {
    private var locationComponent: LocationComponent? = null

    private var tripOriginSymbolBitmap: Bitmap? = null

    override fun setStyle(styleUrl: MapStyleUrl) {
        map.setStyle(Style.Builder().fromUri(styleUrl.url))
    }

    override fun setMarkerList(styledMarkerList: List<MarkerLocationAndStyle>) {
        map.getStyle { style ->
            style.removeLayer(CIRCLES_LAYER_ID)
            style.removeSource(CIRCLES_SOURCE_ID)

            val features = buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList)

            style.addSource(
                GeoJsonSource(CIRCLES_SOURCE_ID, FeatureCollection.fromFeatures(features)),
            )

            style.addLayer(buildCirclesLayer())
        }
    }

    override fun setTripOriginMarker(
        origin: Coordinates,
        iconData: ByteArray,
    ) {
        map.getStyle { style ->
            if (tripOriginSymbolBitmap == null) {
                tripOriginSymbolBitmap = BitmapFactory.decodeByteArray(iconData, 0, iconData.size)
                tripOriginSymbolBitmap?.let { bitmap ->
                    style.addImage(TRIP_ORIGIN_ICON_ID, bitmap)
                }
            }

            style.removeLayer(TRIP_ORIGIN_LAYER_ID)
            style.removeSource(TRIP_ORIGIN_SOURCE_ID)

            style.addSource(
                GeoJsonSource(
                    TRIP_ORIGIN_SOURCE_ID,
                    Feature.fromGeometry(
                        Point.fromLngLat(origin.longitude, origin.latitude),
                    ),
                ),
            )

            val symbolLayer =
                SymbolLayer(TRIP_ORIGIN_LAYER_ID, TRIP_ORIGIN_SOURCE_ID).apply {
                    withProperties(
                        iconImage(TRIP_ORIGIN_ICON_ID),
                        iconAllowOverlap(true),
                        iconOffset(arrayOf(0.0f, TRIP_ORIGIN_ICON_OFFSET_Y)),
                        iconIgnorePlacement(true),
                        iconSize(TRIP_ORIGIN_ICON_SIZE),
                    )
                }
            style.layers.find { layer -> layer.id == CIRCLES_LAYER_ID }?.let { _ ->
                style.addLayerAbove(symbolLayer, CIRCLES_LAYER_ID)
            }
        }
    }

    override fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddingPx: Int,
    ) {
        map.getStyle { _ ->
            locationComponent?.lastKnownLocation?.let { userLocation ->
                val bounds =
                    LatLngBounds
                        .Builder()
                        .include(LatLng(userLocation.latitude, userLocation.longitude))
                        .include(LatLng(toFrame.latitude, toFrame.longitude))
                        .build()

                map.easeCamera(
                    CameraUpdateFactory.newLatLngBounds(
                        bounds,
                        paddingPx,
                    ),
                    animationDurationMillis,
                )
            }
        }
    }

    private fun buildCirclesLayer(): CircleLayer =
        CircleLayer(CIRCLES_LAYER_ID, CIRCLES_SOURCE_ID).apply {
            setProperties(
                circleColor(Expression.toColor(Expression.get("fillColor"))),
                circleStrokeColor(Expression.toColor(Expression.get("strokeColor"))),
                circleStrokeWidth(
                    interpolate(
                        linear(),
                        zoom(),
                        stop(MAX_ZOOM_OUT_LEVEL, literal(MIN_CIRCLE_STROKE_WIDTH)),
                        stop(MAX_ZOOM_IN_LEVEL, literal(MAX_CIRCLE_STROKE_WIDTH)),
                    ),
                ),
                circleRadius(
                    interpolate(
                        linear(),
                        zoom(),
                        stop(MAX_ZOOM_OUT_LEVEL, literal(MIN_CIRCLE_RADIUS)),
                        stop(MAX_ZOOM_IN_LEVEL, literal(MAX_CIRCLE_RADIUS)),
                    ),
                ),
            )
        }

    private fun buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList: List<MarkerLocationAndStyle>): List<Feature?> =
        styledMarkerList.map { marker ->
            Feature
                .fromGeometry(
                    Point.fromLngLat(marker.location.longitude, marker.location.latitude),
                ).apply {
                    addStringProperty(
                        "fillColor",
                        marker.style.fillColorHex,
                    )
                    addStringProperty(
                        "strokeColor",
                        marker.style.borderColorHex,
                    )
                    addNumberProperty("strokeWidth", CIRCLE_STROKE_WIDTH)
                }
        }

    @SuppressLint("MissingPermission")
    internal fun startUserLocationTracking(context: Context) {
        map.getStyle { style ->
            locationComponent =
                map.locationComponent.apply {
                    val locationComponentOptions =
                        LocationComponentOptions
                            .builder(context)
                            .build()

                    activateLocationComponent(
                        LocationComponentActivationOptions
                            .builder(context, style)
                            .locationComponentOptions(locationComponentOptions)
                            .build(),
                    )

                    cameraMode = CameraMode.TRACKING

                    isLocationComponentEnabled = true
                }
            locationComponent?.zoomWhileTracking(15.0, 1000L, null)
        }
    }
}

private const val CIRCLES_LAYER_ID = "LAYER_ID"
private const val CIRCLES_SOURCE_ID = "SOURCE_ID"

private const val TRIP_ORIGIN_LAYER_ID = "ORIGIN_LAYER_ID"
private const val TRIP_ORIGIN_SOURCE_ID = "ORIGIN_SOURCE_ID"
private const val TRIP_ORIGIN_ICON_ID = "origin-icon"
private const val TRIP_ORIGIN_ICON_SIZE = 1.1f
