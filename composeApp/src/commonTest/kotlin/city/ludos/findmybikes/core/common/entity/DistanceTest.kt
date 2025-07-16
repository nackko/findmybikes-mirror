/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 16, 2025 by nackko.
 */

package city.ludos.findmybikes.core.common.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class DistanceTest {
    @Test
    fun `fromMeters sets meters correctly`() {
        val d = Distance.fromMeters(123.0)
        assertEquals(123.0, d.meters, EPSILON)
    }

    @Test
    fun `fromKilometers converts to meters`() {
        val d = Distance.fromKilometers(2.5)
        assertEquals(2_500.0, d.meters, EPSILON)
    }

    @Test
    fun `kilometres property returns meters divided by 1000`() {
        val d = Distance(1_500.0)
        assertEquals(1.5, d.kilometres, EPSILON)
    }

    @Test
    fun `raw constructor does not alter value`() {
        val d = Distance(500.0)
        assertEquals(500.0, d.meters, EPSILON)
    }

    @Test
    fun `distances with same meter value are equal and have same hash`() {
        val a = Distance.fromMeters(250.0)
        val b = Distance(250.0)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
    }
}

private const val EPSILON = 1e-9
