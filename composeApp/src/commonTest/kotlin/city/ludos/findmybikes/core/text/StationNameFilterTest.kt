/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.text

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StationNameFilterTest {
    @Test
    fun `normalization trims lowercases and folds diacritics`() {
        assertEquals("metro cote-des-neiges", "  Métro Côte-des-Neiges  ".normalizeStationNameFilter())
    }

    @Test
    fun `matches is case insensitive`() {
        assertTrue("Berri-UQAM".matchesStationNameFilter(filter = "berri"))
        assertTrue("berri-uqam".matchesStationNameFilter(filter = "BERRI"))
    }

    @Test
    fun `matches is accent insensitive on the station name side`() {
        assertTrue("Métro Côte-des-Neiges".matchesStationNameFilter(filter = "metro cote"))
    }

    @Test
    fun `matches is accent insensitive on the filter side`() {
        assertTrue("Metro Cote-des-Neiges".matchesStationNameFilter(filter = "métro côte"))
    }

    @Test
    fun `matches anywhere in the name`() {
        assertTrue("Station Sainte-Hélène".matchesStationNameFilter(filter = "helene"))
    }

    @Test
    fun `matches ignores surrounding whitespace in the filter`() {
        assertTrue("Berri-UQAM".matchesStationNameFilter(filter = "  berri "))
    }

    @Test
    fun `empty or blank filter matches every name`() {
        assertTrue("Berri-UQAM".matchesStationNameFilter(filter = ""))
        assertTrue("Berri-UQAM".matchesStationNameFilter(filter = "   "))
    }

    @Test
    fun `non matching filter does not match`() {
        assertFalse("Berri-UQAM".matchesStationNameFilter(filter = "papineau"))
    }

    @Test
    fun `ligature in name matches expanded filter`() {
        assertTrue("Sœurs-Grises".matchesStationNameFilter(filter = "soeurs"))
    }
}
