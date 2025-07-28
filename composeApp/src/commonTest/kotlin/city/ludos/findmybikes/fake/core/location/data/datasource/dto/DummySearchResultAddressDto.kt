/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 27, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.location.data.datasource.dto

import city.ludos.findmybikes.core.location.data.datasource.dto.SearchResultAddressDto

fun dummySearchResultAddressDto(
    houseNumber: String? = null,
    road: String? = null,
    city: String? = null,
    state: String? = null,
    country: String? = null,
): SearchResultAddressDto = SearchResultAddressDto(houseNumber, road, city, state, country)
