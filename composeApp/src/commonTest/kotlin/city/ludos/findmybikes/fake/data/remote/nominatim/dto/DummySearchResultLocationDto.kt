/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.data.remote.nominatim.dto

import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultAddressDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultLocationDto

fun dummySearchResultLocationDto(
    lat: String = "0.0",
    lon: String = "0.0",
    name: String = "Dummy Place",
    address: SearchResultAddressDto? = null,
): SearchResultLocationDto = SearchResultLocationDto("dummy", lat, lon, name, address)
