/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.fake.data.local.citybikes.dto

import city.ludos.findmybikes.data.remote.citybikes.dto.MobilityNetworkStatusResponseDto

internal fun dummyMobilityNetworkStatusResponseDto() =
    MobilityNetworkStatusResponseDto(
        network = dummyMobilityNetworkStatusDto(),
    )
