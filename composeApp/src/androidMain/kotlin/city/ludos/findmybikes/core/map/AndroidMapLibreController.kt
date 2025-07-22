/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style

@KoverExclude
class AndroidMapLibreController(
    private val map: MapLibreMap,
) : MapController {
    override fun setStyle(style: MapStyleUrl) {
        map.setStyle(
            Style.Builder().fromUri(style.url),
        )
    }
}
