/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude

@KoverExclude
data class MobilityNetwork(
    val id: String,
    val name: String,
    val location: Location,
    val companyList: List<String>,
    val stationList: List<Station>,
    val freeFloatingVehicleList: List<Vehicle>,
)
