/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 31, 2025 by nackko.
 */

package city.ludos.findmybikes.core.domain.location.entity

import kotlin.test.Test
import kotlin.test.assertEquals

class AddressExtensionsTest {
    private data class Case(
        val address: Address,
        val expectedComplete: String,
        val expectedHouseNumberAndRoad: String,
        val description: String,
    )

    @Test
    fun `toCompleteString and toHouseNumberAndRoadString behave as current implementation`() {
        val cases =
            listOf(
                Case(
                    address = Address(),
                    expectedComplete = "null ",
                    expectedHouseNumberAndRoad = "null ",
                    description = "all fields null",
                ),
                Case(
                    address = Address(houseNumber = "123"),
                    expectedComplete = "123 ",
                    expectedHouseNumberAndRoad = "123 ",
                    description = "only house number",
                ),
                Case(
                    address = Address(road = "Main St"),
                    expectedComplete = "null Main St",
                    expectedHouseNumberAndRoad = "null Main St",
                    description = "only road",
                ),
                Case(
                    address = Address(houseNumber = "123", road = ""),
                    expectedComplete = "123 ",
                    expectedHouseNumberAndRoad = "123 ",
                    description = "house number with empty road",
                ),
                Case(
                    address =
                        Address(
                            houseNumber = "123",
                            road = "Main St",
                            city = "Montreal",
                            state = "QC",
                            country = "Canada",
                        ),
                    expectedComplete = "123 Main St, Montreal, QC, Canada",
                    expectedHouseNumberAndRoad = "123 Main St",
                    description = "full address",
                ),
                Case(
                    address =
                        Address(
                            houseNumber = null,
                            road = "Main St",
                            city = "Montreal",
                            state = "",
                            country = null,
                        ),
                    expectedComplete = "null Main St, Montreal",
                    expectedHouseNumberAndRoad = "null Main St",
                    description = "houseNumber null; road and city present; state empty",
                ),
                Case(
                    address =
                        Address(
                            houseNumber = "123",
                            road = "  ", // whitespace is not empty, so preserved
                            city = null,
                            state = null,
                            country = null,
                        ),
                    expectedComplete = "123   ",
                    expectedHouseNumberAndRoad = "123   ",
                    description = "road is whitespace",
                ),
                Case(
                    address =
                        Address(
                            houseNumber = null,
                            road = null,
                            city = "Montreal",
                            state = "QC",
                            country = null,
                        ),
                    expectedComplete = "null Montreal, QC",
                    expectedHouseNumberAndRoad = "null ",
                    description = "only city and state with null house and road",
                ),
            )

        for (c in cases) {
            val complete = c.address.toCompleteString()
            assertEquals(
                c.expectedComplete,
                complete,
                "toCompleteString failed for case: ${c.description}",
            )

            val houseRoad = c.address.toHouseNumberAndRoadString()
            assertEquals(
                c.expectedHouseNumberAndRoad,
                houseRoad,
                "toHouseNumberAndRoadString failed for case: ${c.description}",
            )
        }
    }

    @Test
    fun `toCompleteString with only non-house fields filters out empty ones correctly`() {
        val address =
            Address(
                houseNumber = "123",
                road = "",
                city = "",
                state = "",
                country = "",
            )
        // road/city/state/country are empty → excluded; only house number remains with trailing space
        assertEquals("123 ", address.toCompleteString())
    }
}
