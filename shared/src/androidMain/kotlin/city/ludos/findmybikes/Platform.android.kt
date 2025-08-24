/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import android.content.Context
import android.os.Build
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.mobile
import org.maplibre.android.MapLibre
import org.maplibre.android.WellKnownTileServer

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun createCompassGeolocator() = Geolocator.mobile()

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

actual fun buildDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
    databaseSchema: SqlSchema<QueryResult.Value<Unit>>,
): SqlDriver =
    AndroidSqliteDriver(
        schema = databaseSchema,
        context = platformContext as Context,
        name = databaseName,
    )
