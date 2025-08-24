/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on July 06, 2025 by nackko.
 */

package city.ludos.findmybikes

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import dev.jordond.compass.geolocation.Geolocator

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

actual fun getPlatform(): Platform = JVMPlatform()

actual fun createCompassGeolocator(): Geolocator {
    TODO("Not yet implemented")
}

actual fun initializeMapSdk(platformContext: Any?) {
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
): SqlDriver {
    TODO("Not yet implemented")
}
