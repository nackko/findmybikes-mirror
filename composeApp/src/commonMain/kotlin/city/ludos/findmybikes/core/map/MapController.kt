/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.map.domain.entity.MapStyleUrl
import city.ludos.findmybikes.feature.map.domain.entity.MarkerLocationAndStyle

interface MapController {
    fun setStyle(styleUrl: MapStyleUrl)

    fun setMarkerList(styledMarkerList: List<MarkerLocationAndStyle>)

    fun setTripOriginMarker(
        origin: Coordinates,
        iconData: ByteArray,
    )
}
