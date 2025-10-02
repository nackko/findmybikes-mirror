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
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import androidx.core.graphics.createBitmap
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.CameraPadding
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.entity.TripStepMarkerInfo
import com.google.gson.JsonParser
import kotlinx.serialization.json.Json
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.location.LocationComponent
import org.maplibre.android.location.LocationComponentActivationOptions
import org.maplibre.android.location.LocationComponentOptions
import org.maplibre.android.location.modes.CameraMode
import org.maplibre.android.maps.ImageContent
import org.maplibre.android.maps.ImageStretches
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.expressions.Expression.has
import org.maplibre.android.style.expressions.Expression.interpolate
import org.maplibre.android.style.expressions.Expression.linear
import org.maplibre.android.style.expressions.Expression.literal
import org.maplibre.android.style.expressions.Expression.stop
import org.maplibre.android.style.expressions.Expression.zoom
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.iconOffset
import org.maplibre.android.style.layers.PropertyFactory.iconSize
import org.maplibre.android.style.layers.PropertyFactory.iconTextFit
import org.maplibre.android.style.layers.PropertyFactory.iconTextFitPadding
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textAnchor
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textFont
import org.maplibre.android.style.layers.PropertyFactory.textIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.textOffset
import org.maplibre.android.style.layers.PropertyFactory.textSize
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

    private var debugOverlay: View? = null

    override fun setStyle(styleUrl: MapStyleUrl) {
        map.setStyle(Style.Builder().fromUri(styleUrl.url)) {
            map.uiSettings.apply {
                setAllGesturesEnabled(false)

                isAttributionEnabled = false
                logoGravity = Gravity.START
                attributionGravity = Gravity.TOP
                setLogoMargins(10, 20, 10, 0)
                setAttributionMargins(10, 90, 0, 0)
            }
        }
    }

    override fun setCircleMarkerList(circleMarkerInfoList: List<CircleMarkerInfo>) {
        map.getStyle { style ->
            style.removeLayer(CIRCLES_LAYER_ID)
            style.removeSource(CIRCLES_SOURCE_ID)

            val features = buildGeoJsonWithMarkersStyleAsProperty(circleMarkerInfoList)

            style.addSource(
                GeoJsonSource(CIRCLES_SOURCE_ID, FeatureCollection.fromFeatures(features)),
            )

            style.getLayer(TRIP_MARKERS_LAYER_ID)?.let { tripMarkerLayer ->
                style.addLayerBelow(buildCirclesLayer(), TRIP_MARKERS_LAYER_ID)
            } ?: style.addLayer(buildCirclesLayer())
        }
    }

    override fun setTripStepMarkerList(tripStepMarkerList: List<TripStepMarkerInfo>) {
        map.getStyle { style ->
            // Add all unique icons to the style
            tripStepMarkerList.forEach { markerInfo ->
                if (style.getImage(markerInfo.iconId) == null) {
                    BitmapFactory.decodeByteArray(markerInfo.iconData, 0, markerInfo.iconData?.size ?: 0)?.let { icon ->
                        style.addImage(markerInfo.iconId, icon)
                    }
                }
            }

            if (style.getImage(TRIP_MARKER_TEXT_BACKGROUND_ID) == null) {
                val backgroundBitmap = createWhiteBoxBitmap()
                val stretchX = listOf(ImageStretches(8f, 192f))
                val stretchY = listOf(ImageStretches(8f, 52f))
                val content = ImageContent(8f, 8f, 192f, 52f)

                style.addImage(TRIP_MARKER_TEXT_BACKGROUND_ID, backgroundBitmap, stretchX, stretchY, content)
            }

            style.removeLayer(TRIP_MARKERS_TEXT_LAYER_ID)

            // Remove existing unified layer and source
            style.removeLayer(TRIP_MARKERS_LAYER_ID)
            style.removeSource(TRIP_MARKERS_SOURCE_ID)

            // Create features for all markers
            val features =
                tripStepMarkerList.map { markerInfo ->
                    Feature
                        .fromGeometry(
                            Point.fromLngLat(
                                markerInfo.coordinates.longitude,
                                markerInfo.coordinates.latitude,
                            ),
                        ).apply {
                            // Add properties to each feature for individual styling
                            addStringProperty("iconId", markerInfo.iconId)
                            addNumberProperty("iconSize", markerInfo.iconSize)
                            addProperty("iconOffset", JsonParser.parseString(Json.encodeToString(markerInfo.iconOffset)))
                            markerInfo.text?.let { text ->
                                addStringProperty("textLabel", text)
                            }
                        }
                }

            // Add unified source with all features
            style.addSource(
                GeoJsonSource(
                    TRIP_MARKERS_SOURCE_ID,
                    FeatureCollection.fromFeatures(features),
                ),
            )

            // Create unified symbol layer with data-driven styling
            val symbolLayer =
                SymbolLayer(TRIP_MARKERS_LAYER_ID, TRIP_MARKERS_SOURCE_ID).apply {
                    withProperties(
                        iconImage(get("iconId")), // Use iconId from feature properties
                        iconAllowOverlap(true),
                        iconOffset(get("iconOffset")),
                        iconIgnorePlacement(true),
                        iconSize(get("iconSize")), // Use dynamic size
                    )
                }

            val textLayer =
                SymbolLayer(TRIP_MARKERS_TEXT_LAYER_ID, TRIP_MARKERS_SOURCE_ID).apply {
                    withProperties(
                        // Background
                        iconImage(TRIP_MARKER_TEXT_BACKGROUND_ID),
                        iconTextFit(Property.ICON_TEXT_FIT_BOTH),
                        iconTextFitPadding(arrayOf(0f, 2f, 0f, 2f)),
                        // Text
                        textField(get("textLabel")),
                        textFont(arrayOf("Roboto Black")),
                        textSize(15f),
                        textColor(Color.BLACK),
                        textOffset(arrayOf(0f, -2.7f)),
                        textAnchor(Property.TEXT_ANCHOR_BOTTOM),
                        textAllowOverlap(true),
                        textIgnorePlacement(true),
                        iconAllowOverlap(true),
                        iconIgnorePlacement(true),
                    )
                    withFilter(has("textLabel"))
                }

            style.getLayer(CIRCLES_LAYER_ID)?.let { circleLayer ->
                style.addLayerAbove(symbolLayer, CIRCLES_LAYER_ID)
            } ?: style.addLayer(symbolLayer)

            style.addLayerAbove(textLayer, TRIP_MARKERS_LAYER_ID)
        }
    }

    override fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    ) {
        map.getStyle { _ ->
            locationComponent?.lastKnownLocation?.let { userLocation ->
                animateToFrame(
                    coordinateListToFrame =
                        listOf(
                            toFrame,
                            Coordinates(
                                userLocation.latitude,
                                userLocation.longitude,
                            ),
                        ),
                    animationDurationMillis = animationDurationMillis,
                    paddings = paddings,
                )
            }
        }
    }

    override fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    ) {
        map.getStyle { _ ->

            val latLngList =
                coordinateListToFrame.map { coordinate ->
                    LatLng(coordinate.latitude, coordinate.longitude)
                }

            if (latLngList.size == 1) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        latLngList.first(),
                        SINGLE_LATLNG_FRAME_ZOOM_LEVEL,
                    ),
                    animationDurationMillis,
                )
            } else {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(
                        LatLngBounds.Builder().includes(latLngList).build(),
                        paddings.left,
                        paddings.top,
                        paddings.right,
                        paddings.bottom,
                    ),
                    animationDurationMillis,
                )
            }
        }
    }

    private fun createWhiteBoxBitmap(): Bitmap {
        // Create a blank bitmap with the specified dimensions
        val bitmap = createBitmap(TRIP_MARKER_TEXT_BACKGROUND_WIDTH, TRIP_MARKER_TEXT_BACKGROUND_HEIGHT)
        val canvas = Canvas(bitmap)

        // Set up paint for drawing a white rounded rectangle
        val paint =
            Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
                isAntiAlias = true
            }

        // Draw a rounded white rectangle that fills the bitmap
        val rect =
            RectF(
                // left =
                0f, // top =
                0f, // right =
                TRIP_MARKER_TEXT_BACKGROUND_WIDTH.toFloat(),
                TRIP_MARKER_TEXT_BACKGROUND_HEIGHT.toFloat(),
            )
        canvas.drawRoundRect(rect, 12f, 12f, paint)

        return bitmap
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

    private fun buildGeoJsonWithMarkersStyleAsProperty(styledMarkerList: List<CircleMarkerInfo>): List<Feature?> =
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

private const val SINGLE_LATLNG_FRAME_ZOOM_LEVEL = 14.9
