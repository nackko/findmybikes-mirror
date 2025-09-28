/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect var languageTagBcp47: String

expect fun initializeCurrentLanguageBcp47(platformContext: Any?)

expect fun initializeMapSdk(platformContext: Any?)
