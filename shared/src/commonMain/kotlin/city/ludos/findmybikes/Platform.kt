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

expect object CameraPaddingConstants {
    val TOP: Int
    val MIN_START_PADDING: Int
    val MIN_BOTTOM_PADDING: Int
    val MIN_END_PADDING: Int
    val TRIP_RECAP_PADDING: Int
    val FAB_HORIZONTAL_PADDING: Int
    val FAB_VERTICAL_PADDING: Int
}
