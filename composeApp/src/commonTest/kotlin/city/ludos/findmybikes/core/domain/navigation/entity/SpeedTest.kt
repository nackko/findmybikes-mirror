/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class SpeedTest {
    @Test
    fun `fromKilometersPerHour sets kilometersPerHour correctly`() {
        val s = Speed.fromKilometersPerHour(80.0)
        assertEquals(80.0, s.kilometersPerHour, EPSILON)
    }

    @Test
    fun `fromMetersPerSecond converts to kilometersPerHour correctly`() {
        val s = Speed.fromMetersPerSecond(10.0)
        assertEquals(36.0, s.kilometersPerHour, EPSILON)
    }

    @Test
    fun `metersPerSecond returns kilometersPerHour divided by 3,6 correctly`() {
        val s = Speed(72.0)
        assertEquals(20.0, s.metersPerSecond, EPSILON)
    }

    @Test
    fun `raw constructor does not alter kilometersPerHour`() {
        val s = Speed(55.5)
        assertEquals(55.5, s.kilometersPerHour, EPSILON)
    }

    @Test
    fun `speeds with same value are equal and have same hash`() {
        val a = Speed.fromKilometersPerHour(30.0)
        val b = Speed(30.0)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }
}

private const val EPSILON = 1e-9
