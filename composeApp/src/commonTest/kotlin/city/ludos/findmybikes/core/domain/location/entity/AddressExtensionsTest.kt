/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city
 *
 * Created on September 07, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class AddressExtensionsTest {
    // ---------- toCompleteDisplayString() ----------

    @Test
    fun `completeDisplay - all fields null leads to 'null ' (no trailing details)`() {
        val a = Address()
        assertEquals("null ", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - only houseNumber leads to '123 '`() {
        val a = Address(houseNumber = "123")
        assertEquals("123 ", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - only road leads to 'null Main St'`() {
        val a = Address(road = "Main St")
        assertEquals("null Main St", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - houseNumber with empty road excludes road`() {
        val a = Address(houseNumber = "123", road = "")
        assertEquals("123 ", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - full address joins with commas after first token`() {
        val a =
            Address(
                houseNumber = "123",
                road = "Main St",
                city = "Montreal",
                state = "QC",
                country = "Canada",
            )
        assertEquals("123 Main St, Montreal, QC, Canada", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - road is whitespace is preserved (isNotEmpty == true)`() {
        val a = Address(houseNumber = "123", road = "  ")
        assertEquals("123   ", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - city and state only (no house, no road)`() {
        val a = Address(city = "Montreal", state = "QC")
        assertEquals("null Montreal, QC", a.toCompleteDisplayString())
    }

    @Test
    fun `completeDisplay - houseNumber and city with empty road leads to no comma before city`() {
        val a = Address(houseNumber = "123", road = "", city = "Montreal")
        assertEquals("123 Montreal", a.toCompleteDisplayString())
    }

    // ---------- toHouseNumberAndRoadDisplayString() ----------

    @Test
    fun `houseRoad - both null leads to 'empty string'`() {
        val a = Address()
        assertEquals("", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - only houseNumber leads to empty string`() {
        val a = Address(houseNumber = "123")
        assertEquals("", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - only road leads to emptyString`() {
        val a = Address(road = "Main St")
        assertEquals("", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - null completeString leads to empty string`() {
        val a = Address(road = "Main St", completeString = null)
        assertEquals("", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - completeString leads to split string`() {
        val a = Address(road = "Main St", completeString = "part1, part2, part3")
        assertEquals("part2, part3", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - malformed completeString leads to empty string`() {
        val a = Address(road = "Main St", completeString = "part1, part2")
        assertEquals("", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - houseNumber with empty road leads to '123 null' (empty filtered out)`() {
        val a = Address(houseNumber = "123", road = "")
        assertEquals("123 null", a.toHouseNumberAndRoadDisplayString())
    }

    @Test
    fun `houseRoad - whitespace road is preserved`() {
        val a = Address(houseNumber = "123", road = "  ")
        assertEquals("123   ", a.toHouseNumberAndRoadDisplayString())
    }

    // ---------- toCompleteString() ----------

    @Test
    fun `completeString - serializes five parts with pipes and 'null' for nulls`() {
        val a =
            Address(
                houseNumber = "123",
                road = null, // -> "null"
                city = "", // -> "" (empty stays empty)
                state = "QC",
                country = null, // -> "null"
            )
        assertEquals("123|null||QC|null", a.toCompleteString())
    }

    @Test
    fun `completeString - all nulls becomes 'null|null|null|null|null'`() {
        val a = Address()
        assertEquals("null|null|null|null|null", a.toCompleteString())
    }

    // ---------- toAddress() ----------

    @Test
    fun `toAddress - parses blanks as null and shorter input is allowed`() {
        val parsed = "123|Main||QC|".toAddress()
        assertEquals(Address(houseNumber = "123", road = "Main", city = null, state = "QC", country = null), parsed)

        val short = "1|A".toAddress()
        assertEquals(Address(houseNumber = "1", road = "A", city = null, state = null, country = null), short)
    }

    @Test
    fun `toAddress - treats whitespace tokens as null (isNotBlank == false)`() {
        val parsed = "10|  |  |ST|  ".toAddress()
        assertEquals(Address(houseNumber = "10", road = null, city = null, state = "ST", country = null), parsed)
    }

    @Test
    fun `roundtrip - with no null-or-blank fields is lossless`() {
        val original =
            Address(
                houseNumber = "10",
                road = "Main",
                city = "City",
                state = "ST",
                country = "Country",
            )
        val roundtrip = original.toCompleteString().toAddress()
        assertEquals(original, roundtrip)
    }
}
