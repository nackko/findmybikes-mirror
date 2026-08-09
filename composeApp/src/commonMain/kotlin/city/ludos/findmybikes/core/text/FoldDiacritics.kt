/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 08, 2026 by nackko.
 */

package city.ludos.findmybikes.core.text

// java.text.Normalizer is not available in commonMain; a Latin folding table
// covers the station-name alphabets of the supported locales.
internal fun String.foldDiacritics(): String =
    buildString(capacity = length) {
        this@foldDiacritics.forEach { character ->
            val folded = DIACRITIC_FOLDING_MAP[character]
            if (folded != null) {
                append(folded)
            } else {
                append(character)
            }
        }
    }

private val DIACRITIC_FOLDING_MAP: Map<Char, String> =
    mapOf(
        'à' to "a",
        'â' to "a",
        'ä' to "a",
        'á' to "a",
        'ã' to "a",
        'å' to "a",
        'ç' to "c",
        'è' to "e",
        'é' to "e",
        'ê' to "e",
        'ë' to "e",
        'ì' to "i",
        'í' to "i",
        'î' to "i",
        'ï' to "i",
        'ñ' to "n",
        'ò' to "o",
        'ó' to "o",
        'ô' to "o",
        'ö' to "o",
        'õ' to "o",
        'ù' to "u",
        'ú' to "u",
        'û' to "u",
        'ü' to "u",
        'ý' to "y",
        'ÿ' to "y",
        'æ' to "ae",
        'œ' to "oe",
        'À' to "A",
        'Â' to "A",
        'Ä' to "A",
        'Á' to "A",
        'Ã' to "A",
        'Å' to "A",
        'Ç' to "C",
        'È' to "E",
        'É' to "E",
        'Ê' to "E",
        'Ë' to "E",
        'Ì' to "I",
        'Í' to "I",
        'Î' to "I",
        'Ï' to "I",
        'Ñ' to "N",
        'Ò' to "O",
        'Ó' to "O",
        'Ô' to "O",
        'Ö' to "O",
        'Õ' to "O",
        'Ù' to "U",
        'Ú' to "U",
        'Û' to "U",
        'Ü' to "U",
        'Ý' to "Y",
        'Æ' to "AE",
        'Œ' to "OE",
    )
