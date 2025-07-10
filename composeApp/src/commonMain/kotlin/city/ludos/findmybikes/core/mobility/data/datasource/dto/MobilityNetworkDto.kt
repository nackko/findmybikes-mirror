/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.data.datasource.dto

import city.ludos.findmybikes.core.annotation.KoverExclude
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@KoverExclude
@Serializable
data class MobilityNetworkDto(
    val id: String,
    val name: String,
    val location: LocationDto,
    val href: String,
    @SerialName("company") val companyList: List<String>,
    @SerialName("stations") val stationList: List<StationDto>,
    @SerialName("vehicleList") val vehicleList: List<VehicleDto>? = null,
)
