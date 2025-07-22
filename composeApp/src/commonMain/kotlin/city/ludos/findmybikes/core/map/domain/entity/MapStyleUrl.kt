/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 21, 2025 by nackko.
 */

package city.ludos.findmybikes.core.map.domain.entity

import city.ludos.findmybikes.BuildKonfig
import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
enum class MapStyleUrl(
    val url: String,
) {
    DARK("https://api.maptiler.com/maps/streets-v2-dark/style.json?key=${BuildKonfig.MAPTILER_API_KEY}"),
    LIGHT("https://api.maptiler.com/maps/streets-v2/style.json?key=${BuildKonfig.MAPTILER_API_KEY}"),
}
