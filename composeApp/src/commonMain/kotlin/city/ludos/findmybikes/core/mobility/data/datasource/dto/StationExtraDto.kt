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
data class StationExtraDto(
    val uid: String? = null,
    @Serializable(with = IntOrBooleanAsIntSerializer::class)
    val renting: Int? = null,
    @Serializable(with = IntOrBooleanAsIntSerializer::class)
    val returning: Int? = null,
    @SerialName("last_updated") val lastUpdated: Long? = null,
    @SerialName("has_ebikes") val hasEbikes: Boolean? = null,
    @SerialName("ebikes") val ebikeCount: Int? = null,
    @SerialName("payment") val paymentMethodList: List<String>? = null,
    @SerialName("payment-terminal") val hasPaymentTerminal: Boolean? = null,
    @SerialName("slots") val totalSlotCount: Int? = null,
    @SerialName("rental_uris") val rentalUris: RentalUrisDto? = null,
)
