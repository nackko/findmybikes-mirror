/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 04, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadString
import city.ludos.findmybikes.core.location.domain.entity.TripLeg
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination
import city.ludos.findmybikes.core.location.domain.entity.TripStep.DestinationStationStep
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Origin
import city.ludos.findmybikes.core.location.domain.entity.TripStep.OriginStationStep
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreLocation.CLLocationCoordinate2DMake
import platform.Foundation.NSString
import platform.Foundation.create
import platform.MapKit.MKLaunchOptionsDirectionsModeKey
import platform.MapKit.MKLaunchOptionsDirectionsModeWalking
import platform.MapKit.MKMapItem
import platform.MapKit.MKPlacemark

actual fun initializeNavigationAppContext(platformContext: Any?) {
    // no op
}

@OptIn(BetaInteropApi::class)
actual fun openNavigationApp(leg: TripLeg.Defined) {
    val src = mkItem(coords = leg.depart.coordinates, name = label(step = leg.depart))
    val dst = mkItem(coords = leg.arrival.coordinates, name = label(step = leg.arrival))

    val modeKey =
        when (leg.mode) {
            VehicleType.Legs -> MKLaunchOptionsDirectionsModeWalking
            VehicleType.Ebike,
            VehicleType.Scooter,
            VehicleType.Bike,
            -> NSString.create(string = "MKLaunchOptionsDirectionsModeCycling")
            is VehicleType.Unknown -> MKLaunchOptionsDirectionsModeWalking
        }

    val items =
        if (leg.depart is Origin) {
            listOf(dst)
        } else {
            listOf(src, dst)
        }

    MKMapItem.openMapsWithItems(
        mapItems = items,
        launchOptions = mapOf(MKLaunchOptionsDirectionsModeKey to modeKey),
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun mkItem(
    coords: Coordinates,
    name: String?,
): MKMapItem {
    val placemark =
        MKPlacemark(
            coordinate = CLLocationCoordinate2DMake(latitude = coords.latitude, longitude = coords.longitude),
            addressDictionary = null,
        )
    return MKMapItem(placemark = placemark).apply {
        if (!name.isNullOrBlank()) setName(name)
    }
}

private fun label(step: TripStep): String? =
    when (step) {
        is Origin -> null
        is OriginStationStep -> step.name
        is DestinationStationStep -> step.name
        is Destination -> step.name ?: step.address?.toHouseNumberAndRoadString()
    }
