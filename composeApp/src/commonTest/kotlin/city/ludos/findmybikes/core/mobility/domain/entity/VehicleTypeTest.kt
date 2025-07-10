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

class VehicleTypeTest {
    @Test
    fun `fromString null returns Unknown with empty rawValue`() {
        val vt = VehicleType.fromString(null)
        assertTrue(actual = vt is VehicleType.Unknown)
        assertEquals(expected = "", actual = vt.rawValue)
    }

    @Test
    fun `fromString empty returns Unknown with empty rawValue`() {
        val vt = VehicleType.fromString("")
        assertTrue(actual = vt is VehicleType.Unknown)
        assertEquals(expected = "", actual = vt.rawValue)
    }

    @Test
    fun `fromString bike returns Bike object`() {
        assertEquals(expected = VehicleType.Bike, actual = VehicleType.fromString("bike"))
        assertEquals(expected = VehicleType.Bike, actual = VehicleType.fromString("Bike"))
        assertEquals(expected = VehicleType.Bike, actual = VehicleType.fromString("BIKE"))
    }

    @Test
    fun `fromString ebike returns Ebike object`() {
        assertEquals(expected = VehicleType.Ebike, actual = VehicleType.fromString("ebike"))
        assertEquals(expected = VehicleType.Ebike, actual = VehicleType.fromString("Ebike"))
        assertEquals(expected = VehicleType.Ebike, actual = VehicleType.fromString("EBIKE"))
    }

    @Test
    fun `fromString scooter returns Scooter object`() {
        assertEquals(expected = VehicleType.Scooter, actual = VehicleType.fromString("scooter"))
        assertEquals(expected = VehicleType.Scooter, actual = VehicleType.fromString("Scooter"))
        assertEquals(expected = VehicleType.Scooter, actual = VehicleType.fromString("SCOOTER"))
    }

    @Test
    fun `fromString unknown value returns Unknown with original rawValue`() {
        val input = "Hoverboard"
        val vt = VehicleType.fromString(input)
        assertTrue(actual = vt is VehicleType.Unknown)
        assertEquals(expected = input, actual = (vt as VehicleType.Unknown).rawValue)
    }
}
