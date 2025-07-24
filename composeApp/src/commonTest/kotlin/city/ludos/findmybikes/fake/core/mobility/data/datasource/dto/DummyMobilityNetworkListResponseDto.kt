/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.core.mobility.data.datasource.dto

import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkDto
import city.ludos.findmybikes.core.mobility.data.datasource.dto.MobilityNetworkListResponseDto

internal fun dummyMobilityNetworkListResponseDto() =
    MobilityNetworkListResponseDto(
        networkList =
            listOf(
                MobilityNetworkDto(
                    id = "1",
                    name = "name1",
                    location = dummyLocationDto(),
                    href = "href1",
                    companyList = listOf("company1", "company2"),
                ),
                MobilityNetworkDto(
                    id = "2",
                    name = "name2",
                    location = dummyLocationDto(),
                    href = "href2",
                    companyList = listOf("company3", "company4"),
                ),
            ),
    )
