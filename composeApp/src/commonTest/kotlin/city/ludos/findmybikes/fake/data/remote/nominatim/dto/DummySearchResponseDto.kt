/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.data.remote.nominatim.dto

import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResponseDto
import city.ludos.findmybikes.data.remote.osmnominatim.dto.SearchResultLocationDto

fun dummySearchResponseDto(vararg entries: SearchResultLocationDto): SearchResponseDto = entries.toList()
