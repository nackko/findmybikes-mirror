/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 29, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource

import city.ludos.findmybikes.core.annotation.KoverExclude
import java.text.Normalizer
import java.util.Locale

@KoverExclude // desktop version is the same
actual fun foldForSearch(toFold: String): String {
    val nfd = Normalizer.normalize(toFold, Normalizer.Form.NFD)
    return nfd.replace(regex = DIACRITICS_REGEX, replacement = "").lowercase(Locale.ROOT)
}
