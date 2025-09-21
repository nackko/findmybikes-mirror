/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 20, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase

fun buildDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver {
    val driver =
        buildPlatformDatabaseDriver(
            platformContext = platformContext,
            databaseName = databaseName,
        )

    val currentVersion = driver.getVersion()
    if (currentVersion == 0L) {
        // Fresh database - create schema
        FindmybikesDatabase.Companion.Schema
            .create(driver)
            .value
        driver.setVersion(version = FindmybikesDatabase.Companion.Schema.version)
    } else if (currentVersion < FindmybikesDatabase.Companion.Schema.version) {
        // Existing database - run migrations
        FindmybikesDatabase.Companion.Schema
            .migrate(
                driver = driver,
                oldVersion = currentVersion,
                newVersion = FindmybikesDatabase.Companion.Schema.version,
            ).value
        driver.setVersion(version = FindmybikesDatabase.Companion.Schema.version)
    }

    return driver
}

expect fun buildPlatformDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver

private fun SqlDriver.getVersion(): Long {
    val mapper = { cursor: SqlCursor ->
        QueryResult.Value(value = if (cursor.next().value) cursor.getLong(index = 0) else null)
    }
    return executeQuery(
        identifier = null,
        sql = "PRAGMA user_version",
        mapper = mapper,
        parameters = 0,
        binders = null,
    ).value ?: 0L
}

private fun SqlDriver.setVersion(version: Long) {
    execute(
        identifier = null,
        sql = "PRAGMA user_version = $version",
        parameters = 0,
        binders = null,
    )
}
