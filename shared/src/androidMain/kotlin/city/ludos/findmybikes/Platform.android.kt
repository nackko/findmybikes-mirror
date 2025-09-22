/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer
import java.util.Locale
import kotlin.concurrent.Volatile

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun initializeMapSdk(platformContext: Any?) {
    platformContext?.let {
        @Suppress("UNCHECKED_CAST")
        val ctx = platformContext as Context
        MapLibre.getInstance(
            ctx,
            null,
            WellKnownTileServer.MapLibre,
        )
    }
}

actual object CameraPaddingConstants {
    actual val TOP: Int
        get() = 200
    actual val MIN_START_PADDING: Int
        get() = 100
    actual val MIN_BOTTOM_PADDING: Int
        get() = 100
    actual val MIN_END_PADDING: Int
        get() = 65
    actual val TRIP_RECAP_PADDING: Int
        get() = 460
    actual val FAB_HORIZONTAL_PADDING: Int
        get() = 250
    actual val FAB_VERTICAL_PADDING: Int
        get() = 250
}

@Volatile
actual var languageTagBcp47: String = Locale.getDefault().toLanguageTag()

actual fun initializeCurrentLanguageBcp47(platformContext: Any?) {
    languageTagBcp47 = platformContext?.let {
        @Suppress("UNCHECKED_CAST")
        val ctx = platformContext as Context

        if (Build.VERSION.SDK_INT >= 33) {
            val localeManager = ctx.getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales?.get(0)?.toLanguageTag() ?: Locale.getDefault().toLanguageTag()
        } else {
            Locale.getDefault().toLanguageTag()
        }
    } ?: Locale.getDefault().toLanguageTag()
}
