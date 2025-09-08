/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.data

import city.ludos.findmybikes.core.data.database.SelectAllFavorites
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.favorite.entity.FavoriteType
import city.ludos.findmybikes.core.domain.location.entity.Address
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.domain.location.entity.toHouseNumberAndRoadDisplayString
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationAddress
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationPlace
import city.ludos.findmybikes.core.location.domain.entity.TripStep.Destination.DestinationStation

fun SelectAllFavorites.toDomain(): Favorite =
    Favorite(
        id = id,
        displayName = display_name.ifEmpty { default_name.orEmpty().ifEmpty { address?.toHouseNumberAndRoadDisplayString().orEmpty() } },
        uiIndex = ui_order_index.toInt(),
        destination =
            when (type) {
                FavoriteType.STATION ->
                    DestinationStation(
                        coordinates =
                            Coordinates(
                                latitude = latitude,
                                longitude = longitude,
                            ),
                        name = default_name.orEmpty(),
                        stationId = station_id.orEmpty(),
                    )
                FavoriteType.PLACE ->
                    DestinationPlace(
                        coordinates =
                            Coordinates(
                                latitude = latitude,
                                longitude = longitude,
                            ),
                        name = default_name.orEmpty(),
                        address = address,
                    )
                FavoriteType.ADDRESS ->
                    DestinationAddress(
                        coordinates =
                            Coordinates(
                                latitude = latitude,
                                longitude = longitude,
                            ),
                        name = address?.toHouseNumberAndRoadDisplayString().orEmpty(),
                        address = address ?: Address(),
                    )
            },
    )
