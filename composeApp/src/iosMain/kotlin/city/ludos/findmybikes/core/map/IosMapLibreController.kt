/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import MapLibre.MLNAltitudeForZoomLevel
import MapLibre.MLNCircleStyleLayer
import MapLibre.MLNCoordinateBounds
import MapLibre.MLNIconTextFit
import MapLibre.MLNMapCamera
import MapLibre.MLNMapView
import MapLibre.MLNMapViewDelegateProtocol
import MapLibre.MLNOrnamentPositionTopLeft
import MapLibre.MLNPointFeature
import MapLibre.MLNShapeSource
import MapLibre.MLNStyle
import MapLibre.MLNSymbolStyleLayer
import MapLibre.MLNTextAnchor
import MapLibre.MLNUserTrackingModeFollow
import MapLibre.MLNUserTrackingModeNone
import MapLibre.valueWithMLNIconTextFit
import MapLibre.valueWithMLNTextAnchor
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.CameraPadding
import city.ludos.findmybikes.feature.map.domain.entity.CircleMarkerInfo
import city.ludos.findmybikes.feature.map.domain.entity.TripStepMarkerInfo
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.cValue
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGContextSetFillColorWithColor
import platform.CoreGraphics.CGPointMake
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSData
import platform.Foundation.NSExpression
import platform.Foundation.NSPredicate
import platform.Foundation.NSThread
import platform.Foundation.NSURL
import platform.Foundation.NSValue
import platform.Foundation.dataWithBytes
import platform.UIKit.UIBezierPath
import platform.UIKit.UIColor
import platform.UIKit.UIEdgeInsetsMake
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetCurrentContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIImage
import platform.UIKit.valueWithCGPoint
import platform.UIKit.valueWithUIEdgeInsets
import platform.darwin.NSObject
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.min
import kotlin.math.sin

@KoverExclude
@OptIn(ExperimentalForeignApi::class)
class IosMapLibreController(
    private val map: MLNMapView,
) : MapController {
    private var pendingStyleBlocks = mutableListOf<(MLNStyle) -> Unit>()
    private var proxyDelegate: NSObject? = null
    private var previousDelegate: MLNMapViewDelegateProtocol? = null

    override fun setStyle(styleUrl: MapStyleUrl) {
        map.setStyleURL(
            styleURL = NSURL(string = styleUrl.url),
        )
        map.userTrackingMode = MLNUserTrackingModeNone

        map.userInteractionEnabled = false

        // Set logo position and margins (CGPoint with x and y offsets)
        map.logoViewPosition = MLNOrnamentPositionTopLeft
        map.logoViewMargins = CGPointMake(5.0, 5.0)

        map.attributionButton.hidden = true
    }

    override fun setCircleMarkerList(circleMarkerInfoList: List<CircleMarkerInfo>) {
        runWhenStyleReady { style ->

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
            } ?: style.addLayer(layer = buildLayer(source))
        }
    }

    override fun setTripStepMarkerList(tripStepMarkerList: List<TripStepMarkerInfo>) {
        runWhenStyleReady { style ->

            // Add all unique icons to the style
            tripStepMarkerList.forEach { markerInfo ->
                if (style.imageForName(name = markerInfo.iconId) == null) {
                    // Decode PNG bytes into a UIImage
                    val nsData =
                        markerInfo.iconData!!.usePinned { pinned ->
                            NSData.dataWithBytes(
                                bytes = pinned.addressOf(index = 0),
                                length = markerInfo.iconData!!.size.toULong(),
                            )
                        }
                    val uiImage = UIImage.imageWithData(nsData)
                    uiImage?.let { style.setImage(image = it, forName = markerInfo.iconId) }
                }
            }

            // Add text background image if it doesn't exist
            if (style.imageForName(name = TRIP_MARKER_TEXT_BACKGROUND_ID) == null) {
                val backgroundImage = createWhiteBoxBitmap()
                backgroundImage?.let {
                    style.setImage(image = it, forName = TRIP_MARKER_TEXT_BACKGROUND_ID)
                }
            }

            // Remove existing layers and source
            style
                .layerWithIdentifier(identifier = TRIP_MARKERS_TEXT_LAYER_ID)
                ?.let { layer -> style.removeLayer(layer = layer) }
            style
                .layerWithIdentifier(identifier = TRIP_MARKERS_LAYER_ID)
                ?.let { layer -> style.removeLayer(layer = layer) }
            style
                .sourceWithIdentifier(identifier = TRIP_MARKERS_SOURCE_ID)
                ?.let { source -> style.removeSource(source = source) }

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
                        val attributesMap =
                            mutableMapOf<Any?, Any?>(
                                "iconId" to markerInfo.iconId,
                                "iconScale" to markerInfo.iconScaleIOS,
                                "iconOffset" to markerInfo.iconOffset.map { value -> value * TRIP_ICONS_OFFSET_SCALE_FACTOR },
                            )

                        // Only add textLabel if text exists
                        markerInfo.text?.let { text ->
                            attributesMap["textLabel"] = text
                        }

                        attributes = attributesMap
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

            // Create text layer with background
            val textLayer =
                MLNSymbolStyleLayer(
                    identifier = TRIP_MARKERS_TEXT_LAYER_ID,
                    source = source,
                ).apply {
                    // Background
                    iconImageName = NSExpression.expressionForConstantValue(obj = TRIP_MARKER_TEXT_BACKGROUND_ID)
                    iconTextFit =
                        NSExpression.expressionForConstantValue(
                            obj =
                                NSValue.valueWithMLNIconTextFit(
                                    MLNIconTextFit.MLNIconTextFitBoth,
                                ),
                        )
                    iconTextFitPadding =
                        NSExpression.expressionForConstantValue(
                            obj = NSValue.valueWithUIEdgeInsets(UIEdgeInsetsMake(0.0, 2.0, 0.0, 2.0)),
                        )

                    // Text properties
                    text = NSExpression.expressionForKeyPath(keyPath = "textLabel")
                    textFontNames = NSExpression.expressionForConstantValue(obj = listOf(".SFUIText-Bold", "system"))
                    textFontSize = NSExpression.expressionForConstantValue(obj = 15.0)
                    textColor = NSExpression.expressionForConstantValue(obj = UIColor.blackColor)
                    textOffset =
                        NSExpression.expressionForConstantValue(obj = NSValue.valueWithCGPoint(CGPointMake(0.0, -2.7)))
                    textAnchor =
                        NSExpression.expressionForConstantValue(obj = NSValue.valueWithMLNTextAnchor(MLNTextAnchor.MLNTextAnchorBottom))

                    // Allow overlap and ignore placement
                    textAllowsOverlap = NSExpression.expressionForConstantValue(obj = true)
                    textIgnoresPlacement = NSExpression.expressionForConstantValue(obj = true)
                    iconAllowsOverlap = NSExpression.expressionForConstantValue(obj = true)
                    iconIgnoresPlacement = NSExpression.expressionForConstantValue(obj = true)

                    // Filter to only show features with textLabel
                    predicate = NSPredicate.predicateWithFormat("textLabel != nil")
                }

            // Insert layers above the circle layer
            style.layerWithIdentifier(identifier = CIRCLES_LAYER_ID)?.let { circleLayer ->
                style.insertLayer(symbolLayer, aboveLayer = circleLayer)
            } ?: style.addLayer(symbolLayer)

            style.insertLayer(textLayer, aboveLayer = symbolLayer)
        }
    }

    override fun animateToFrame(
        coordinateListToFrame: List<Coordinates>,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    ) {
        runWhenStyleReady { _ ->

            val bounds = calculateBounds(coordinateListToFrame)

            val durationSeconds = animationDurationMillis.toDouble() / 1_000.0

            val targetCamera = map.computeCameraForBoundsWithPadding(bounds, paddings)
            if (targetCamera != null) {
                map.flyToCamera(
                    camera = targetCamera,
                    withDuration = durationSeconds,
                    completionHandler = null,
                )
            }
        }
    }

    private fun MLNMapView.computeCameraForBoundsWithPadding(
        bounds: CValue<MLNCoordinateBounds>,
        padding: CameraPadding.DirectionalCameraPadding,
    ): MLNMapCamera? {
        // 1. Current state
        val currentZoom = this.zoomLevel
        val existingCamera = this.camera
        val heading = existingCamera.heading
        val pitch = existingCamera.pitch

        // 2. Viewport minus padding
        val viewWidth = this.bounds.useContents { size.width }
        val viewHeight = this.bounds.useContents { size.height }
        val availableWidth = viewWidth - padding.left - padding.right
        val availableHeight = viewHeight - padding.top - padding.bottom
        if (availableWidth <= 0.0 || availableHeight <= 0.0) return null

        // 3. Extract bounds corners
        var swLat = 0.0
        var swLon = 0.0
        var neLat = 0.0
        var neLon = 0.0
        bounds.useContents {
            swLat = this.sw.latitude
            swLon = this.sw.longitude
            neLat = this.ne.latitude
            neLon = this.ne.longitude
        }

        // 4. Web Mercator projection helpers
        fun project(
            lat: Double,
            lon: Double,
        ): Pair<Double, Double> {
            val x = (lon + 180.0) / 360.0
            val sinLat = sin(lat * PI / 180.0)
            val y = 0.5 - ln((1 + sinLat) / (1 - sinLat)) / (4 * PI)
            return x to y
        }

        val (xSW, ySW) = project(swLat, swLon)
        val (xNE, yNE) = project(neLat, neLon)

        // 5. Span with antimeridian handling
        var dx = xNE - xSW
        if (dx < 0) dx += 1.0
        val dy = ySW - yNE // Web Mercator Y decreases northwards

        // 6. Compute target zoom to fit into padded area
        val tileSize = 512.0
        val zoomX = log2(availableWidth / (dx * tileSize))
        val zoomY = log2(availableHeight / (dy * tileSize))
        val rawZoom =
            if (zoomX.isFinite() && zoomY.isFinite()) {
                min(zoomX, zoomY)
            } else {
                currentZoom
            }
        val zoom = rawZoom.coerceIn(this.minimumZoomLevel, this.maximumZoomLevel)

        // 7. Geographic center with longitude normalization
        val centerLat = (swLat + neLat) / 2.0
        var centerLon = (swLon + neLon) / 2.0
        centerLon = ((centerLon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        val centerCoordinate = CLLocationCoordinate2DMake(centerLat, centerLon)

        // 8. Convert zoom to altitude (needs zoom, pitch, latitude, and viewport size)
        val altitude =
            MLNAltitudeForZoomLevel(
                zoom,
                pitch,
                centerLat,
                CGSizeMake(viewWidth, viewHeight),
            )

        // 9. Base camera for projection
        val baseCamera =
            MLNMapCamera.cameraLookingAtCenterCoordinate(
                centerCoordinate,
                altitude = altitude,
                pitch = pitch,
                heading = heading,
            )

        // 10. Temporarily apply to compute shifted center
        val originalCamera = this.camera
        this.setCamera(baseCamera, animated = false)

        val offsetX = (padding.right - padding.left) / 2.0
        val offsetY = (padding.bottom - padding.top) / 2.0
        val midX = viewWidth / 2.0
        val midY = viewHeight / 2.0
        val desiredCenterPoint = CGPointMake(midX + offsetX, midY + offsetY)
        val shiftedCenterCoordinate = this.convertPoint(desiredCenterPoint, toCoordinateFromView = this)

        // 11. Restore original to avoid flicker
        this.setCamera(originalCamera, animated = false)

        // 12. Final camera with shifted center
        return MLNMapCamera.cameraLookingAtCenterCoordinate(
            shiftedCenterCoordinate,
            altitude = altitude,
            pitch = pitch,
            heading = heading,
        )
    }

    override fun animateToFrameWithUserLocation(
        toFrame: Coordinates,
        animationDurationMillis: Int,
        paddings: CameraPadding.DirectionalCameraPadding,
    ) {
        runWhenStyleReady { _ ->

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
                    paddings = paddings,
                )
            }
        }
    }

    private fun createWhiteBoxBitmap(): UIImage? {
        val width = TRIP_MARKER_TEXT_BACKGROUND_WIDTH.toDouble()
        val height = TRIP_MARKER_TEXT_BACKGROUND_HEIGHT.toDouble()

        // Create a graphics context
        UIGraphicsBeginImageContextWithOptions(
            size = CGSizeMake(width, height),
            opaque = false,
            scale = 0.0, // Use device scale
        )

        val context = UIGraphicsGetCurrentContext() ?: return null

        // Set up white fill color
        CGContextSetFillColorWithColor(context, UIColor.whiteColor.CGColor)

        // Create rounded rectangle path
        val rect = CGRectMake(0.0, 0.0, width, height)
        val path = UIBezierPath.bezierPathWithRoundedRect(rect, cornerRadius = 12.0)

        // Fill the path
        path.fill()

        // Get the image from context
        val image = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()

        return image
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

    private fun runWhenStyleReady(block: (MLNStyle) -> Unit) {
        check(NSThread.isMainThread()) { "Map/style operations must run on the main thread" }

        val styleNow = map.style
        if (styleNow != null) {
            block(styleNow)
            return
        }

        // Queue the work until the style loads
        pendingStyleBlocks.add(block)

        // Already waiting? don't replace the proxy
        if (proxyDelegate != null) return

        val prev = map.delegate
        previousDelegate = prev

        val proxy =
            object : NSObject(), MLNMapViewDelegateProtocol {
                override fun mapView(
                    mapView: MLNMapView,
                    didFinishLoadingStyle: MLNStyle,
                ) {
                    // Flush queued blocks
                    val toRun = pendingStyleBlocks
                    pendingStyleBlocks = mutableListOf()
                    toRun.forEach { it(didFinishLoadingStyle) }

                    // Forward to previous delegate if present
                    previousDelegate?.mapView(mapView, didFinishLoadingStyle)

                    // Restore previous delegate (one-shot behavior like Android getStyle { })
                    map.delegate = previousDelegate
                    previousDelegate = null
                    proxyDelegate = null
                }
            }

        proxyDelegate = proxy
        map.delegate = proxy
    }

    internal fun startUserLocationTracking() {
        map.showsUserLocation = true
        map.userTrackingMode = MLNUserTrackingModeFollow
    }
}

private const val TRIP_ICONS_OFFSET_SCALE_FACTOR = 3
