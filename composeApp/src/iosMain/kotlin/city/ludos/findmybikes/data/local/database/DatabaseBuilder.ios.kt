/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.data.local.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import city.ludos.findmybikes.core.data.database.FindmybikesDatabase
import co.touchlab.sqliter.DatabaseConfiguration

actual fun buildPlatformDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver =
    NativeSqliteDriver(
        schema = FindmybikesDatabase.Companion.Schema,
        name = databaseName,
        onConfiguration = { config ->
            config.copy(
                extendedConfig =
                    DatabaseConfiguration.Extended(
                        foreignKeyConstraints = true,
                    ),
            )
        },
    )
