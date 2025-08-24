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

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun createCompassGeolocator(): Geolocator

expect fun initializeMapSdk(platformContext: Any?)

expect fun buildDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
    databaseSchema: SqlSchema<QueryResult.Value<Unit>>,
): SqlDriver

expect object CameraPaddingConstants {
    val TOP: Int
    val MIN_START_PADDING: Int
    val MIN_BOTTOM_PADDING: Int
    val MIN_END_PADDING: Int
    val TRIP_RECAP_PADDING: Int
    val FAB_HORIZONTAL_PADDING: Int
    val FAB_VERTICAL_PADDING: Int
}
