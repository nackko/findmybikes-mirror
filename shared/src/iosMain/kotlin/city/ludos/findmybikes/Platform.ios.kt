/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages
import platform.Foundation.scriptCode
import platform.UIKit.UIDevice
import kotlin.concurrent.Volatile

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun initializeMapSdk(platformContext: Any?) { /*no op*/ }

@Volatile
actual var languageTagBcp47: String =
    (NSBundle.mainBundle.preferredLocalizations.firstOrNull() as? String)
        ?.takeIf { appLocalizationTag -> appLocalizationTag.isNotEmpty() }
        ?: (NSLocale.preferredLanguages.firstOrNull() as? String)
            ?.takeIf { systemLocalizationTag -> systemLocalizationTag.isNotEmpty() }
        ?: buildLocaleFromComponents(NSLocale.currentLocale)

actual fun initializeCurrentLanguageBcp47(platformContext: Any?) {
    // no op
}

private fun buildLocaleFromComponents(locale: NSLocale): String {
    val lang = locale.languageCode
    val script = locale.scriptCode
    val region = locale.countryCode

    // lang[-Script][-REGION]
    return buildString {
        append(lang)
        if (!script.isNullOrEmpty()) append('-').append(script)
        if (!region.isNullOrEmpty()) append('-').append(region)
    }
}
