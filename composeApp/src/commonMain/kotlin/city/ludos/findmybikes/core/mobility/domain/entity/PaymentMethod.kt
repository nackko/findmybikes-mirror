/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

sealed class PaymentMethod {
    object Key : PaymentMethod()

    object CreditCard : PaymentMethod()

    object TransitCard : PaymentMethod()

    data class Unknown(
        val rawValue: String,
    ) : PaymentMethod()

    companion object {
        fun fromString(value: String?): PaymentMethod =
            when (value?.lowercase()) {
                "key" -> Key
                "creditcard" -> CreditCard
                "transitcard" -> TransitCard
                else -> Unknown(rawValue = value ?: "")
            }
    }
}
