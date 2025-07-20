/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.navigation.entity

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals

class AngleTest {
    @Test
    fun `fromDegrees leaves values in 0 excluded, 360 included when given a normal angle`() {
        val a = Angle.fromDegrees(45.0)
        assertEquals(45.0, a.degrees, EPSILON)
    }

    @Test
    fun `fromDegrees wraps values  strictly superior to 360`() {
        val a = Angle.fromDegrees(370.0)
        assertEquals(10.0, a.degrees, EPSILON)
        val b = Angle.fromDegrees(1080.0) // 3×360
        assertEquals(0.0, b.degrees, EPSILON)
    }

    @Test
    fun `fromDegrees handles negative inputs`() {
        val a = Angle.fromDegrees(-10.0)
        assertEquals(350.0, a.degrees, EPSILON)
        val b = Angle.fromDegrees(-370.0)
        assertEquals(350.0, b.degrees, EPSILON)
    }

    @Test
    fun `radians property converts degrees to radians correctly`() {
        val zero = Angle(0.0).radians
        assertEquals(0.0, zero, EPSILON)

        val right = Angle(90.0).radians
        assertEquals(PI / 2.0, right, EPSILON)

        val straight = Angle(180.0).radians
        assertEquals(PI, straight, EPSILON)

        val full = Angle(360.0).radians
        assertEquals(2 * PI, full, EPSILON)
    }

    @Test
    fun `raw constructor does not normalize degrees`() {
        val a = Angle(720.0)
        assertEquals(720.0, a.degrees, EPSILON)
    }
}

private const val EPSILON = 1e-9
