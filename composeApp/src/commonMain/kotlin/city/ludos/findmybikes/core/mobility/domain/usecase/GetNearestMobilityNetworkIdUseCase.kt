/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.MobilityNetworkException.EmptyLocationList
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.navigation.extension.distanceTo
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkLocation

typealias MobilityNetworkId = String

class GetNearestMobilityNetworkIdUseCase {
    operator fun invoke(
        networkList: List<MobilityNetworkLocation>,
        userCoordinates: Coordinates,
    ): MobilityNetworkId =
        if (networkList.isNotEmpty()) {
            networkList
                .minBy { networkLocation ->
                    networkLocation.location.distanceTo(destination = userCoordinates).meters
                }.id
        } else {
            throw EmptyLocationList
        }
}
