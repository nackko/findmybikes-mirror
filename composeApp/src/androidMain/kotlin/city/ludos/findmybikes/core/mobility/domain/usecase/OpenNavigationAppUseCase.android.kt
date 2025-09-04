/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 04, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.asLatLon
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType.Legs

private var appContext: Context? = null

@KoverExclude
actual fun openNavigationApp(leg: TripLeg.Defined) {
    appContext?.let { context ->
        val intentList =
            buildList {
                add(googleMapsIntent(leg.depart.coordinates, leg.arrival.coordinates, leg.mode))
                add(osmandIntent(leg.depart.coordinates, leg.arrival.coordinates, leg.mode))
            }.filter { it.resolveActivity(context.packageManager) != null }

        if (intentList.isEmpty()) {
            // Fallback to a browser with Google Maps universal URL
            context.startActivity(
                googleMapsIntent(leg.depart.coordinates, leg.arrival.coordinates, leg.mode)
                    .apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        setPackage(null)
                    },
            )
        } else {
            val primary = intentList.first()
            val chooser =
                Intent.createChooser(primary, "Open directions with…").apply {
                    if (intentList.size > 1) putExtra(Intent.EXTRA_INITIAL_INTENTS, intentList.drop(1).toTypedArray())
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(chooser)
        }
    }
}

@KoverExclude
actual fun initializeNavigationAppContext(platformContext: Any?) {
    appContext = platformContext as? Context
}

@KoverExclude
private fun osmandIntent(
    origin: Coordinates,
    dest: Coordinates,
    mode: VehicleType,
): Intent {
    val profile = if (mode == Legs) OSMAND_WALK_MODE else OSMAND_BIKE_MODE
    val url = "https://osmand.net/map/?start=${origin.asLatLon()}&end=${dest.asLatLon()}&profile=$profile"
    return Intent(Intent.ACTION_VIEW, url.toUri())
        .maybeSetPackage(PKG_OSMAND_PLUS, PKG_OSMAND)
}

@KoverExclude
private fun googleMapsIntent(
    origin: Coordinates,
    dest: Coordinates,
    mode: VehicleType,
): Intent {
    val travel = if (mode == Legs) GMAPS_WALK_MODE else GMAPS_BIKE_MODE
    val url =
        "https://www.google.com/maps/dir/?api=1" +
            "&origin=${origin.asLatLon()}" +
            "&destination=${dest.asLatLon()}" +
            "&travelmode=$travel"
    return Intent(Intent.ACTION_VIEW, url.toUri()).maybeSetPackage(PKG_GOOGLE_MAPS)
}

@KoverExclude
private fun Intent.maybeSetPackage(vararg packageList: String): Intent {
    appContext?.let { context ->
        for (packageName in packageList) {
            try {
                context.packageManager.getPackageInfo(packageName, 0)
                setPackage(packageName)
                break
            } catch (_: Exception) {
                // not installed
            }
        }
    }
    return this
}

private const val PKG_GOOGLE_MAPS = "com.google.android.apps.maps"
private const val PKG_OSMAND = "net.osmand"
private const val PKG_OSMAND_PLUS = "net.osmand.plus"

private const val OSMAND_WALK_MODE = "pedestrian"
private const val OSMAND_BIKE_MODE = "bicycle"
private const val GMAPS_WALK_MODE = "walking"
private const val GMAPS_BIKE_MODE = "bicycling"
