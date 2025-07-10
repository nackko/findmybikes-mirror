/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 09, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.entity

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaymentMethodTest {
    @Test
    fun `fromString null returns Unknown with empty rawValue`() {
        val pm = PaymentMethod.fromString(null)
        assertTrue(actual = pm is PaymentMethod.Unknown)
        assertEquals(expected = "", actual = pm.rawValue)
    }

    @Test
    fun `fromString empty returns Unknown with empty rawValue`() {
        val pm = PaymentMethod.fromString("")
        assertTrue(actual = pm is PaymentMethod.Unknown)
        assertEquals(expected = "", actual = pm.rawValue)
    }

    @Test
    fun `fromString key returns Key object`() {
        assertEquals(expected = PaymentMethod.Key, actual = PaymentMethod.fromString("key"))
        assertEquals(expected = PaymentMethod.Key, actual = PaymentMethod.fromString("Key"))
        assertEquals(expected = PaymentMethod.Key, actual = PaymentMethod.fromString("KEY"))
    }

    @Test
    fun `fromString creditcard returns CreditCard object`() {
        assertEquals(expected = PaymentMethod.CreditCard, actual = PaymentMethod.fromString("creditcard"))
        assertEquals(expected = PaymentMethod.CreditCard, actual = PaymentMethod.fromString("CreditCard"))
        assertEquals(expected = PaymentMethod.CreditCard, actual = PaymentMethod.fromString("CREDITCARD"))
    }

    @Test
    fun `fromString transitcard returns TransitCard object`() {
        assertEquals(expected = PaymentMethod.TransitCard, actual = PaymentMethod.fromString("transitcard"))
        assertEquals(expected = PaymentMethod.TransitCard, actual = PaymentMethod.fromString("TransitCard"))
        assertEquals(expected = PaymentMethod.TransitCard, actual = PaymentMethod.fromString("TRANSITCARD"))
    }

    @Test
    fun `fromString unknown value returns Unknown with original rawValue`() {
        val input = "FoO-baR"
        val pm = PaymentMethod.fromString(input)
        assertTrue(actual = pm is PaymentMethod.Unknown)
        assertEquals(expected = input, actual = pm.rawValue)
    }
}
