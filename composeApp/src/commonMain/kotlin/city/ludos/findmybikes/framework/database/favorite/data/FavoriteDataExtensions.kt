/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 05, 2025 by nackko.
 */

package city.ludos.findmybikes.framework.database.favorite.data

import city.ludos.findmybikes.core.data.database.SelectAllFavorites
import city.ludos.findmybikes.core.domain.favorite.entity.Favorite
import city.ludos.findmybikes.core.domain.location.entity.Coordinates

fun SelectAllFavorites.toDomain(): Favorite =
    Favorite(
        id = id,
        name = default_name,
        displayName = display_name,
        uiIndex = ui_order_index.toInt(),
        coordinates =
            Coordinates(
                latitude = latitude,
                longitude = longitude,
            ),
    )
