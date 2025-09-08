/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (c) 2025 ludos.city Inc.
 *
 * Created on September 06, 2025 by nackko.
 */

package city.ludos.findmybikes.core.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual fun buildPlatformDatabaseDriver(
    platformContext: Any?,
    databaseName: String,
): SqlDriver =
    NativeSqliteDriver(
        schema = FindmybikesDatabase.Schema,
        name = databaseName,
    )
