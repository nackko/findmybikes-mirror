/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 25, 2025 by nackko.
 */

package city.ludos.findmybikes.core.mobility.domain.usecase

import city.ludos.findmybikes.core.domain.MobilityNetworkException.EmptyLocationList
import city.ludos.findmybikes.core.domain.location.entity.Coordinates
import city.ludos.findmybikes.core.mobility.domain.entity.MobilityNetworkDetails
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GetNearestMobilityNetworkDetailsUseCaseTest {
    private val useCase = GetNearestMobilityNetworkDetailsUseCase()

    @Test
    fun `invoke returns nearest network details`() {
        val userCoordinates = Coordinates(latitude = 45.5017, longitude = -73.5673) // Montreal

        val far =
            MobilityNetworkDetails(
                id = "far",
                name = "Far Network",
                href = "https://example.com/far",
                location = Coordinates(latitude = 45.832655, longitude = 6.159266), // Sabine
                city = "Saint Jorioz",
                country = "France",
            )
        val close =
            MobilityNetworkDetails(
                id = "close",
                name = "Close Network",
                href = "https://example.com/close",
                location = Coordinates(latitude = 45.5020, longitude = -73.5670), // near Montreal
                city = "Montreal",
                country = "Canada",
            )

        val networkList = listOf(far, close)

        val result = useCase(networkList, userCoordinates)

        // verify it's the close network
        assertEquals("close", result.id)
        assertEquals("Close Network", result.name)
        assertEquals("Montreal", result.city)
        assertEquals("https://example.com/close", result.href)
    }

    @Test
    fun `invoke throws EmptyLocationList when network list is empty`() {
        val userCoordinates = Coordinates(latitude = 45.5017, longitude = -73.5673)

        assertFailsWith<EmptyLocationList> {
            useCase(emptyList(), userCoordinates)
        }
    }
}
