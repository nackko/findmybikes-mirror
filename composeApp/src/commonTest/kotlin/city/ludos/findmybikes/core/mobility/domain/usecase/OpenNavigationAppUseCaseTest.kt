/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 04, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.location.domain.entity.TripLeg.Defined
import city.ludos.findmybikes.core.location.domain.entity.TripStep
import city.ludos.findmybikes.core.mobility.domain.entity.VehicleType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.minutes

class OpenNavigationAppUseCaseTest {
    private fun leg(
        name: String,
        start: Coordinates = Coordinates(45.0, -73.0),
        end: Coordinates = Coordinates(45.1, -73.1),
    ): Defined =
        Defined(
            depart =
                TripStep.Destination.DestinationStation(
                    coordinates = start,
                    name = "$name start",
                    stationId = "station-1",
                ),
            arrival =
                TripStep.Destination.DestinationStation(
                    coordinates = end,
                    name = "$name end",
                    stationId = "station-2",
                ),
            duration = 5.minutes,
            mode = VehicleType.Legs,
        )

    @Test
    fun `invoke calls injected opener with provided leg`() {
        // capture calls
        val calls = mutableListOf<Defined>()
        val useCase = OpenNavigationAppUseCase { l -> calls += l }
        val expected = leg("A")

        useCase(expected)

        assertEquals(1, calls.size)
        assertSame(expected, calls.first())
    }

    @Test
    fun `multiple invocations forward each leg to opener in order`() {
        val calls = mutableListOf<Defined>()
        val useCase = OpenNavigationAppUseCase { l -> calls += l }

        val first = leg("First")
        val second = leg("Second", start = Coordinates(46.0, -72.0), end = Coordinates(46.2, -72.2))

        useCase(first)
        useCase(second)

        assertEquals(listOf(first, second), calls)
    }

    @Test
    fun `exceptions from opener propagate to caller`() {
        val boom = IllegalStateException("boom")
        val useCase = OpenNavigationAppUseCase { _ -> throw boom }

        val l = leg("X")

        val thrown =
            assertFailsWith<IllegalStateException> {
                useCase(l)
            }
        assertSame(boom, thrown)
    }
}
