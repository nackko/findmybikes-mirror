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
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.entity.TripStep.DestinationStation
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStation
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginUser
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
    private val map: MapLibreMap,
) : MapController {
    private var locationComponent: LocationComponent? = null

    private var tripStepSymbolBitmap: Bitmap? = null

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

            style.addLayerBelow(buildCirclesLayer(), TRIP_ORIGIN_STATION_LAYER_ID)
        }
    }

    override fun setTripStepMarker(
        step: TripStep,
        iconData: ByteArray,
    ) {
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
            }

        val iconSize =
            when (step) {
                is Destination -> TRIP_DESTINATION_ICON_SIZE
                is DestinationStation -> TODO()
                is OriginStation -> TRIP_ORIGIN_STATION_ICON_SIZE
                is OriginUser -> TODO()
            }

        map.getStyle { style ->
            if (style.getImage(iconId) == null) {
                BitmapFactory.decodeByteArray(iconData, 0, iconData.size)?.let { icon ->
                    style.addImage(iconId, icon)
                }
            }

            style.removeLayer(layerId)
            style.removeSource(sourceId)

            style.addSource(
                GeoJsonSource(
                    sourceId,
                    Feature.fromGeometry(
                        Point.fromLngLat(
                            step.coordinates.longitude,
                            step.coordinates.latitude,
                        ),
                    ),
                ),
            )

            val symbolLayer =
                SymbolLayer(layerId, sourceId).apply {
                    withProperties(
                        iconImage(iconId),
                        iconAllowOverlap(true),
                        iconOffset(arrayOf(0.0f, iconOffsetY)),
                        iconIgnorePlacement(true),
                        iconSize(iconSize),
                    )
                }
            style.addLayerAbove(symbolLayer, CIRCLES_LAYER_ID)
        }
    }

    override fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddingPx: Int,
    ) {
        map.getStyle { _ ->
            locationComponent?.lastKnownLocation?.let { userLocation ->
                animateToFrame(
                    listOf(
                        toFrame,
                        Coordinates(
                            userLocation.latitude,
                            userLocation.longitude,
                        ),
                    ),
                    animationDurationMillis,
                    paddingPx,
                )
            }
        }
    }

    override fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddingPx: Int,
    ) {
        map.getStyle { _ ->
            val boundsBuilder = LatLngBounds.Builder()
            coordinateListToFrame.forEach { coordinates ->
                boundsBuilder.include(LatLng(coordinates.latitude, coordinates.longitude))
            }
            map.easeCamera(
                CameraUpdateFactory.newLatLngBounds(
                    boundsBuilder.build(),
                    paddingPx,
                ),
                animationDurationMillis,
            )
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

private const val TRIP_ORIGIN_STATION_ICON_SIZE = 1.1f
private const val TRIP_DESTINATION_ICON_SIZE = 1.5f
