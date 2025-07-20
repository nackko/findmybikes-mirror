/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import city.ludos.findmybikes.core.annotation.KoverExclude
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@KoverExclude
@OptIn(ExperimentalTime::class)
data class Station(
    val id: String,
    val name: String,
    val coordinates: Coordinates,
    val availability: StationAvailability,
    val timestamp: Instant,
    val lastUpdated: Instant,
    val paymentMethodList: List<PaymentMethod>,
    val hasPaymentTerminal: Boolean,
)
