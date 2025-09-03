/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on August 29, 2025 by nackko.
 */

package city.ludos.findmybikes.core.location.data.datasource

import kotlinx.cinterop.BetaInteropApi
import platform.Foundation.NSString
import platform.Foundation.create
import platform.Foundation.decomposedStringWithCanonicalMapping

@OptIn(BetaInteropApi::class)
actual fun foldForSearch(toFold: String): String {
    val nfd: String = NSString.create(string = toFold).decomposedStringWithCanonicalMapping()
    return DIACRITICS_REGEX.replace(input = nfd, replacement = "").lowercase()
}
