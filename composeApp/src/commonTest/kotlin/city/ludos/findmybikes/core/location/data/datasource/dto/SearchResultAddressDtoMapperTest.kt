/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on Sept 03, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource.dto

import city.ludos.findmybikes.core.domain.location.entity.Address
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SearchResultAddressDtoMapperTest {
    @Test
    fun `non-empty fields map 1-1`() {
        val dto =
            SearchResultAddressDto(
                houseNumber = "123",
                road = "Main St",
                city = "Ville",
                state = "QC",
                country = "CA",
            )

        val domain = dto.toDomain()

        assertEquals(
            Address(
                houseNumber = "123",
                road = "Main St",
                city = "Ville",
                state = "QC",
                country = "CA",
            ),
            domain,
        )
    }

    @Test
    fun `empty strings become null`() {
        val dto =
            SearchResultAddressDto(
                houseNumber = "",
                road = "",
                city = "",
                state = "",
                country = "",
            )

        val domain = dto.toDomain()

        assertNull(domain.houseNumber)
        assertNull(domain.road)
        assertNull(domain.city)
        assertNull(domain.state)
        assertNull(domain.country)
    }

    @Test
    fun `nulls remain null (all fields null)`() {
        val dto = SearchResultAddressDto() // every field null by default

        val domain = dto.toDomain()

        assertNull(domain.houseNumber)
        assertNull(domain.road)
        assertNull(domain.city)
        assertNull(domain.state)
        assertNull(domain.country)
    }

    @Test
    fun `whitespace-only strings are NOT trimmed and are preserved`() {
        val dto =
            SearchResultAddressDto(
                houseNumber = "  ",
                road = "   ",
                city = " ",
                state = "\t",
                country = "\n",
            )

        val domain = dto.toDomain()

        // takeIf { isNotEmpty() } keeps whitespace (not blank check)
        assertEquals("  ", domain.houseNumber)
        assertEquals("   ", domain.road)
        assertEquals(" ", domain.city)
        assertEquals("\t", domain.state)
        assertEquals("\n", domain.country)
    }

    @Test
    fun `mixed null, empty, and non-empty map correctly`() {
        val dto =
            SearchResultAddressDto(
                houseNumber = null,
                road = "",
                city = "Paris",
                state = null,
                country = "FR",
            )

        val domain = dto.toDomain()

        assertNull(domain.houseNumber) // null -> null
        assertNull(domain.road) // empty -> null
        assertEquals("Paris", domain.city) // value preserved
        assertNull(domain.state) // null -> null
        assertEquals("FR", domain.country) // value preserved
    }
}
