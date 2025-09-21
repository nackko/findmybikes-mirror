/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.data.local.citybikes.dto

import city.ludos.findmybikes.data.remote.citybikes.dto.MobilityNetworkDto

internal fun dummyMobilityNetworkDto() =
    MobilityNetworkDto(
        id = "id1",
        name = "name1",
        location = dummyLocationDto(),
        href = "href",
        companyList = listOf("ludos.city inc.", "Dyson"),
    )
