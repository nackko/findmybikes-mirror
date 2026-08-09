/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.text

import kotlin.test.Test
import kotlin.test.assertEquals

class FoldDiacriticsTest {
    @Test
    fun `plain ascii is untouched`() {
        assertEquals("Berri-UQAM 42", "Berri-UQAM 42".foldDiacritics())
    }

    @Test
    fun `empty string is untouched`() {
        assertEquals("", "".foldDiacritics())
    }

    @Test
    fun `lowercase french diacritics are folded`() {
        assertEquals("a a e e e e i i o u u u c", "à â é è ê ë î ï ô û ù ü ç".foldDiacritics())
    }

    @Test
    fun `uppercase french diacritics are folded`() {
        assertEquals("A A E E E E I I O U U U C", "À Â É È Ê Ë Î Ï Ô Û Ù Ü Ç".foldDiacritics())
    }

    @Test
    fun `ligatures expand to two letters`() {
        assertEquals("oeuvre", "œuvre".foldDiacritics())
        assertEquals("OEuvre", "Œuvre".foldDiacritics())
        assertEquals("aequo", "æquo".foldDiacritics())
    }

    @Test
    fun `mixed station name is folded in place`() {
        assertEquals("Metro Cote-des-Neiges", "Métro Côte-des-Neiges".foldDiacritics())
    }

    @Test
    fun `non latin characters are untouched`() {
        assertEquals("永田町 5", "永田町 5".foldDiacritics())
    }
}
