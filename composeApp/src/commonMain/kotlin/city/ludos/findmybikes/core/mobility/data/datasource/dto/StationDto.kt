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
data class StationDto(
    val id: String,
    val name: String?,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: String?,
    @SerialName("free_bikes") val freeBikeCount: Int?,
    @SerialName("empty_slots") val emptySlotCount: Int?,
    val extra: StationExtraDto,
)
