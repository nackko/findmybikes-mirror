/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase

actual fun buildPlatformDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver =
    AndroidSqliteDriver(
        schema = FindmybikesDatabase.Companion.Schema,
        context = platformContext as Context,
        name = databaseName,
        callback =
            object : AndroidSqliteDriver.Callback(FindmybikesDatabase.Companion.Schema) {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    db.setForeignKeyConstraintsEnabled(true)
                }
            },
    )
