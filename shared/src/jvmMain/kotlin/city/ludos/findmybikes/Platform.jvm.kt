/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import java.util.Locale

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun initializeMapSdk(platformContext: Any?) {
}

@Volatile
actual var languageTagBcp47: String =
    System
        .getProperty("user.language")
        ?.let { language ->
            val country = System.getProperty("user.country")
            if (country.isNullOrEmpty()) language else "$language-$country"
        } ?: Locale.getDefault().toLanguageTag()

actual fun initializeCurrentLanguageBcp47(platformContext: Any?) {
    // no op
}
